package vn.parkngo.cloud.backend.controllers;

import com.mongodb.bulk.BulkWriteResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.KRoleAssociation;
import vn.parkngo.cloud.backend.models.KSystemAccount;
import vn.parkngo.cloud.backend.models.RoleAssociation;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.services.SettingService;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api")
@Profile("first-time-setup")
@Slf4j
public class FirstTimeSetupController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired Cfg cfg;
    private @Autowired SettingService settingService;

    @GetMapping("/public/init-root-system-account")
    public ResponseEntity<BaseResponse<?>> initRootSystemAccount() {
        String username = "root";
        String roleName = "ROOT";
        List<SystemAccount> existedAccounts = mongoTemplate.find(new Query(Criteria.where(KSystemAccount.username).is(username)), SystemAccount.class);

        for (SystemAccount account : existedAccounts) {
            mongoTemplate.remove(new Query(
                    Criteria.where(KRoleAssociation.accountNameSpace).is(NS.builder().systemUsers(account.getId()).build())
            ), RoleAssociation.class);
        }

        mongoTemplate.remove(new Query(Criteria.where(KSystemAccount.username).is(username)), SystemAccount.class);
        SystemAccount account = new SystemAccount();
        account.setUsername(username);
        account.setPassword(PasswordUtils.hash(cfg.INIT_ROOT_SYSTEM_ACCOUNT_PASSWORD));
        account.setCreatedAt(System.currentTimeMillis());
        mongoTemplate.save(account);

        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, RoleAssociation.class);
        String accountNameSpace = NS.builder().systemUsers(account.getId()).build();
        List<String> resourceNameSpaces = Arrays.asList(
                NS.builder().headquarters().build(),
                NS.builder().parkingStations().build(),
                NS.builder().headquarterUsers().build(),
                NS.builder().softwareAccounts().build(),
                NS.builder().roleAssociations().build(),
                NS.builder().endUsers().build(),
                NS.builder().parkingCards().build()
        );
        for (String resourceNameSpace : resourceNameSpaces) {
            RoleAssociation association = new RoleAssociation();
            association.setAccountNameSpace(accountNameSpace);
            association.setResourceNameSpace(resourceNameSpace);
            association.setAllowActionNames("List,Get,Put,Post,Delete");
            association.setRoleName(roleName);
            bulkOps.insert(association);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/public/init-settings")
    public ResponseEntity<BaseResponse<?>> initSettings() {
        settingService.set("vipQrBaseUrl", "");
        return ResponseEntity.ok(BaseResponse.success());
    }
}
