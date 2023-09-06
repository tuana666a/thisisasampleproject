package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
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
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.PermissionType;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateVipQrBaseUrlRequest;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserPreferenceRepository;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.services.HeadquarterAccountService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.services.SettingsService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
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
    private @Autowired SimplePermissionRepository simplePermissionRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitAdmin rabbitAdmin;
    private @Autowired PermissionService permissionService;

    @PutMapping("/settings/vip-qr-base-url")
    public ResponseEntity<BaseResponse<Settings>> updateSettings(@NotNull @RequestBody UpdateVipQrBaseUrlRequest body) {
        Settings settings = settingsService.load();
        settings.setVipQrBaseUrl(body.getVipQrBaseUrl());
        Settings savedSettings = settingsService.save(settings);
        return ResponseEntity.ok(BaseResponse.success(savedSettings));
    }

    @PostMapping("/init-root-headquarter")
    public ResponseEntity<?> initRootHeadquarter(@RequestParam(value = "resetPassword", defaultValue = "false") boolean resetPassword) {
        Settings settings = settingsService.load();
        // create headquarter
        Headquarter headquarter = simpleHeadquarterRepository.findOne(QHeadquarter.headquarter.code.eq("root")
                .or(QHeadquarter.headquarter.headquarterCode.eq("root"))).orElseGet(() -> {
            Headquarter n = new Headquarter();
            n.setName("root");
            n.setCode("root");
            n.setHeadquarterCode("root");
            n = simpleHeadquarterRepository.save(n);
            return n;
        });
        ObjectId headquarterId = headquarter.getId();
        boolean isNeedToSaveAccount = false;
        // create account
        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository
                .findOne(QHeadquarterUserAccount.headquarterUserAccount.username.eq("root"))
                .orElseGet(() -> {
                    HeadquarterUserAccount n = new HeadquarterUserAccount();
                    n.setUsername("root");
                    n.setFullName("root");
                    n.setPassword(EncodeUtils.sha256().update(settings.initDataRootAccountPassword).hex());
                    n.setHeadquarterId(headquarter.getId());
                    n = mongoTemplate.save(n);
                    return n;
                });
        if (resetPassword) {
            account.setPassword(EncodeUtils.sha256().update(settings.initDataRootAccountPassword).hex());
            isNeedToSaveAccount = true;
        }
        if (account.getHeadquarterId() != headquarter.getId()) {
            account.setHeadquarterId(headquarter.getId());
            isNeedToSaveAccount = true;
        }
        if (isNeedToSaveAccount) {
            account = simpleHeadquarterUserAccountRepository.save(account);
        }
        ObjectId accountId = account.getId();
        // set allow page codes
        headquarterAccountService.updateAllowPageCodes(PermissionService.createAccountNS(account), String.valueOf(accountId), settings.initDataRootAllowPageCodes);
        mongoTemplate.upsert(
                new Query(Criteria.where(UHeadquarterUserPreference.headquarterUserAccountId).is(accountId)),
                Update.update(UHeadquarterUserPreference.defaultPageCode, settings.initDataRootDefaultPageCode),
                HeadquarterUserPreference.class);
        // set privilege
        QPermission qPermission = QPermission.permission;
        Permission permission = null;
        for (Permission p : simplePermissionRepository.findAll(qPermission.accountNameSpace.eq(PermissionService.createAccountNS(account).build()))) {
            if (Objects.equals(p.getResource(), NS.HEADQUARTER + ".*") && Objects.equals(p.getAction(), ".*")) {
                permission = p;
            }
        }
        if (permission == null) {
            Permission a = new Permission();
            a.setAccountNameSpace(PermissionService.createAccountNS(account).build());
            a.setAccountId(String.valueOf(accountId));
            a.setResource(NS.HEADQUARTER + ".*");
            a.setAction(".*");
            a.setType(PermissionType.REGEX);
            simplePermissionRepository.save(a);
        }
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/auto-ensure-indexes")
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

    @PostMapping("/ensure-indexes")
    public ResponseEntity<String> ensureIndexesV1() {
        mongoTemplate.indexOps(Permission.class).ensureIndex(new Index(UPermission.accountNameSpace, Direction.ASC));
        mongoTemplate.indexOps(EndUserFirebaseMessagingToken.class).ensureIndex(new Index(UEndUserFirebaseMessagingToken.endUserAccountId, Direction.ASC));
        mongoTemplate.indexOps(VIP_QR.class).ensureIndex(new Index(UVIP_QR.code, Direction.ASC));
        mongoTemplate.indexOps(VIP_QR.class).ensureIndex(new Index(UVIP_QR.headquarterId, Direction.ASC));
        mongoTemplate.indexOps(VIP_QR.class).ensureIndex(new Index(UVIP_QR.parkingStationId, Direction.ASC));
        mongoTemplate.indexOps(Notification.class).ensureIndex(new Index(UNotification.headquarterId, Direction.ASC));
        mongoTemplate.indexOps(Notification.class).ensureIndex(new Index(UNotification.parkingStationId, Direction.ASC));
        mongoTemplate.indexOps(ParkingHistory.class).ensureIndex(new Index(UParkingHistory.tspParkingHistoryId, Direction.ASC));
        mongoTemplate.indexOps(ParkingHistory.class).ensureIndex(new Index(UParkingHistory.parkingStationId, Direction.ASC));
        mongoTemplate.indexOps(ParkingHistory.class).ensureIndex(new Index(UParkingHistory.customerPhoneNumber, Direction.ASC));
        mongoTemplate.indexOps(ParkingStationDailyRevenue.class).ensureIndex(new Index(UParkingStationDailyRevenue.parkingStationId, Direction.ASC));
        mongoTemplate.indexOps(ParkingStationNotification.class).ensureIndex(new Index(UParkingStationNotification.headquarterId, Direction.ASC));
        mongoTemplate.indexOps(ParkingStationNotification.class).ensureIndex(new Index(UParkingStationNotification.parkingStationId, Direction.ASC));
        mongoTemplate.indexOps(TspParkingArea.class).ensureIndex(new Index(UTspParkingArea.parking_station_id, Direction.ASC));
        mongoTemplate.indexOps(TspParkingStationDevice.class).ensureIndex(new Index(UTspParkingStationDevice.parking_station_id, Direction.ASC));
        mongoTemplate.indexOps(TspUserVehicleOpLog.class).ensureIndex(new Index(UTspUserVehicleOpLog.parking_station_id, Direction.ASC));
        mongoTemplate.indexOps(ParkingStation.class).ensureIndex(new Index(UParkingStation.headquarterId, Direction.ASC));
        mongoTemplate.indexOps(ParkingStation.class).ensureIndex(new GeospatialIndex(UParkingStation.geoLocation).typed(GeoSpatialIndexType.GEO_2DSPHERE));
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
