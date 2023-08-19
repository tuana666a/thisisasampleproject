package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mapping.context.MappingContext;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.*;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.constants.AccountHasPrivilegeType;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateVipQrBaseUrlRequest;
import vn.parkngo.cloud.backend.repositories.SimpleAccountHasPrivilegeRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserPreferenceRepository;
import vn.parkngo.cloud.backend.services.HeadquarterAccountService;
import vn.parkngo.cloud.backend.services.SettingsService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.HeadquarterUserPreferenceUtils;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/system")
@Validated
@Slf4j
public class SystemController {
    private @Autowired SettingsService settingsService;
    private @Autowired SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;
    private @Autowired SimpleHeadquarterRepository simpleHeadquarterRepository;
    private @Autowired HeadquarterAccountService headquarterAccountService;
    private @Autowired SimpleHeadquarterUserPreferenceRepository simpleHeadquarterUserPreferenceRepository;
    private @Autowired Config config;
    private @Autowired SimpleAccountHasPrivilegeRepository simpleAccountHasPrivilegeRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitAdmin rabbitAdmin;

    @PutMapping("/settings/vip-qr-base-url")
    public ResponseEntity<BaseResponse<Settings>> updateSettings(@NotNull @RequestBody UpdateVipQrBaseUrlRequest body) {
        Settings settings = settingsService.load();
        settings.setVipQrBaseUrl(body.getVipQrBaseUrl());
        Settings savedSettings = settingsService.save(settings);
        return ResponseEntity.ok(BaseResponse.success(savedSettings));
    }

    @PostMapping("/init-root-account")
    public ResponseEntity<?> initRootAccount(@RequestParam(value = "f", defaultValue = "false") boolean force) {
        Settings settings = settingsService.load();
        // create headquarter
        Headquarter headquarter = simpleHeadquarterRepository.findOne(QHeadquarter.headquarter.code.eq("root")
                .or(QHeadquarter.headquarter.headquarterCode.eq("root"))).orElse(new Headquarter());
        headquarter.setName("root");
        headquarter.setCode("root");
        headquarter.setHeadquarterCode("root");
        Headquarter savedHeadquarter = simpleHeadquarterRepository.save(headquarter);
        // create account
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository
                .findOne(QHeadquarterUserAccount.headquarterUserAccount.username.eq("root"))
                .orElse(new HeadquarterUserAccount());
        account.setUsername("root");
        account.setFullName("root");
        // set password
        if (account.getPassword() == null) {
            account.setPassword(EncodeUtils.sha256().update(settings.initDataRootAccountPassword).hex());
        }
        if (force) {
            account.setPassword(EncodeUtils.sha256().update(settings.initDataRootAccountPassword).hex());
        }
        account.setHeadquarterId(savedHeadquarter.getId());
        HeadquarterUserAccount savedAccount = simpleHeadquarterUserAccountRepository.save(account);
        // set allow page codes
        headquarterAccountService.updateAllowPageCodesOf(savedAccount, settings.initDataRootAllowPageCodes);
        QHeadquarterUserPreference qPreference = QHeadquarterUserPreference.headquarterUserPreference;
        HeadquarterUserPreference preference = simpleHeadquarterUserPreferenceRepository
                .findOne(qPreference.headquarterUserAccountId.eq(account.getId()))
                .orElseGet(() -> HeadquarterUserPreferenceUtils.createWithAccountId(account.getId()));
        preference.setDefaultPageCode(settings.initDataRootDefaultPageCode);
        simpleHeadquarterUserPreferenceRepository.save(preference);
        // set privilege
        QAccountHasPrivilege qPrivilege = QAccountHasPrivilege.accountHasPrivilege;
        Iterator<AccountHasPrivilege> iPrivilege = simpleAccountHasPrivilegeRepository
                .findAll(qPrivilege.accountNameSpace.eq(NS.create().headquarters(savedHeadquarter.getId())
                        .accounts(savedAccount.getId()).build()))
                .iterator();
        AccountHasPrivilege privilege = null;
        while (iPrivilege.hasNext()) {
            AccountHasPrivilege a = iPrivilege.next();
            if (Objects.equals(a.getResource(), ".*") && Objects.equals(a.getPrivilegeCode(), ".*")) {
                privilege = a;
            }
        }
        if (privilege == null) {
            AccountHasPrivilege a = new AccountHasPrivilege();
            a.setAccountNameSpace(NS.create()
                    .headquarters(savedHeadquarter.getId())
                    .accounts(savedAccount.getId())
                    .build());
            a.setAccountId(savedAccount.getId().toHexString());
            a.setResource(".*");
            a.setPrivilegeCode(".*");
            a.setType(AccountHasPrivilegeType.REGEX);
            simpleAccountHasPrivilegeRepository.save(a);
        }
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/ensure-indexes")
    public ResponseEntity<?> ensureIndexes() {
        MappingContext<? extends MongoPersistentEntity<?>, MongoPersistentProperty> mappingContext = mongoTemplate.getConverter().getMappingContext();
        IndexResolver resolver = new MongoPersistentEntityIndexResolver(mappingContext);
        // consider only entities that are annotated with @Document
        mappingContext.getPersistentEntities()
                .stream()
                .filter(x -> x.isAnnotationPresent(Document.class))
                .forEach(x -> {
                    try {
                        IndexOperations indexOps = mongoTemplate.indexOps(x.getType());
                        for (IndexDefinition y : resolver.resolveIndexFor(x.getType())) {
                            indexOps.ensureIndex(y);
                            log.info("{} {}", x.getType().getSimpleName(), y.getIndexKeys().toJson());
                        }
                    } catch (Exception e) {
                        log.error(x.getType().getName(), e);
                    }
                });
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/v1/ensure-indexes")
    public ResponseEntity<String> ensureIndexesV1() {
        mongoTemplate.indexOps(AccountHasPrivilege.class).ensureIndex(new Index("accountNameSpace", Direction.ASC));
        mongoTemplate.indexOps(EndUserFirebaseMessagingToken.class).ensureIndex(new Index("endUserAccountId", Direction.ASC));
        mongoTemplate.indexOps(VIP_QR.class).ensureIndex(new Index("code", Direction.ASC));
        mongoTemplate.indexOps(VIP_QR.class).ensureIndex(new Index("headquarterId", Direction.ASC));
        mongoTemplate.indexOps(VIP_QR.class).ensureIndex(new Index("parkingStationId", Direction.ASC));
        mongoTemplate.indexOps(Notification.class).ensureIndex(new Index("headquarterId", Direction.ASC));
        mongoTemplate.indexOps(Notification.class).ensureIndex(new Index("parkingStationId", Direction.ASC));
        mongoTemplate.indexOps(ParkingHistory.class).ensureIndex(new Index("tspParkingHistoryId", Direction.ASC));
        mongoTemplate.indexOps(ParkingHistory.class).ensureIndex(new Index("parkingStationId", Direction.ASC));
        mongoTemplate.indexOps(ParkingHistory.class).ensureIndex(new Index("customerPhoneNumber", Direction.ASC));
        mongoTemplate.indexOps(ParkingStationDailyRevenue.class).ensureIndex(new Index("parkingStationId", Direction.ASC));
        mongoTemplate.indexOps(ParkingStationNotification.class).ensureIndex(new Index("headquarterId", Direction.ASC));
        mongoTemplate.indexOps(ParkingStationNotification.class).ensureIndex(new Index("parkingStationId", Direction.ASC));
        mongoTemplate.indexOps(TspParkingArea.class).ensureIndex(new Index("parking_station_id", Direction.ASC));
        mongoTemplate.indexOps(TspParkingStationDevice.class).ensureIndex(new Index("parking_station_id", Direction.ASC));
        mongoTemplate.indexOps(TspUserVehicleOpLog.class).ensureIndex(new Index("parking_station_id", Direction.ASC));
        mongoTemplate.indexOps(ParkingStation.class).ensureIndex(new Index("headquarterId", Direction.ASC));
        mongoTemplate.indexOps(ParkingStation.class).ensureIndex(new GeospatialIndex("geoLocation").typed(GeoSpatialIndexType.GEO_2DSPHERE));
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/auto-declare-queues")
    public ResponseEntity<?> autoDeclareQueues() throws IllegalArgumentException, IllegalAccessException {
        List<String> list = new LinkedList<>();
        for (Field x : QueueName.class.getDeclaredFields()) {
            if (Modifier.isStatic(x.getModifiers()) && Modifier.isPublic(x.getModifiers())
                    && Modifier.isFinal(x.getModifiers())) {
                String value = (String) x.get(NS.class);
                Queue queue = new Queue(value);
                rabbitAdmin.declareQueue(queue);
                list.add(value);
            }
        }
        log.info("{}", list);
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/auto-declare-exchanges")
    public ResponseEntity<?> autoDeclareExchanges()
            throws IllegalArgumentException, IllegalAccessException {
        List<String> list = new LinkedList<>();
        for (Field x : NS.class.getDeclaredFields()) {
            if (Modifier.isStatic(x.getModifiers()) && Modifier.isPublic(x.getModifiers())
                    && Modifier.isFinal(x.getModifiers())) {
                String value = (String) x.get(NS.class);
                DirectExchange exchange = new DirectExchange(value, true, false);
                rabbitAdmin.declareExchange(exchange);
                list.add(value);
            }
        }
        log.info("{}", list);
        return ResponseEntity.ok("ok");
    }
}
