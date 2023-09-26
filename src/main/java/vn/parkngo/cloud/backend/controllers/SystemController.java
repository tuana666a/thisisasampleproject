package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.PermissionType;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateVipQrBaseUrlRequest;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.services.HeadquarterAccountService;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.services.SettingsService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;

import javax.validation.constraints.NotNull;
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
    private @Autowired SimplePermissionRepository simplePermissionRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired PermissionService permissionService;

    @PutMapping("/settings/vip-qr-base-url")
    public ResponseEntity<BaseResponse<Settings>> updateSettings(@NotNull @RequestBody UpdateVipQrBaseUrlRequest body) {
        Settings settings = settingsService.load();
        settings.setVipQrBaseUrl(body.getVipQrBaseUrl());
        Settings savedSettings = settingsService.save(settings);
        return ResponseEntity.ok(BaseResponse.success(savedSettings));
    }

    // TODO: remove: this task will be done one time only by system root, there will be a web interface for that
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
                UHeadquarterUserPreference.defaultPageCode(settings.initDataRootDefaultPageCode),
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
}
