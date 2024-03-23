package vn.parkngo.cloud.backend.on.startup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class PrepareSystemRootAccount implements CommandLineRunner {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired Cfg cfg;

    @Override
    public void run(String... args) throws Exception {
        log.info("Prepare system root account");
        boolean isNeedToSave = false;
        String username = "root";
        String roleName = "ROOT";
        List<SystemAccount> accounts = mongoTemplate.find(new Query(
                Criteria.where(KSystemAccount.username).is(username)
        ), SystemAccount.class);
        SystemAccount account = null;
        if (accounts.isEmpty()) {
            account = new SystemAccount();
            account.setUsername(username);
            account.setPassword(PasswordUtils.hash(cfg.INIT_SYSTEM_ROOT_PASSWORD));
            account.setCreatedAt(System.currentTimeMillis());
            isNeedToSave = true;
        }
        if (accounts.size() == 1) {
            account = accounts.get(0);
        }
        if (accounts.size() >= 2) {
            throw new SafeException("found two system user root accounts");
        }
        String hashedPassword = PasswordUtils.hash(cfg.INIT_SYSTEM_ROOT_PASSWORD);
        if (!Objects.equals(account.getPassword(), hashedPassword)) {
            account.setPassword(hashedPassword);
            isNeedToSave = true;
        }
        if (isNeedToSave) {
            log.info("Reset system root account password: {}", cfg.INIT_SYSTEM_ROOT_PASSWORD);
            account = mongoTemplate.save(account);
        }
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, RoleAssociation.class);
        String accountNameSpace = NS.builder().systemUsers(account.getId()).build();
        List<String> resourceNameSpaces = Arrays.asList(
                NS.builder().headquarters().build(),
                NS.builder().parkingStations().build(),
                NS.builder().headquarterUsers().build(),
                NS.builder().softwareAccounts().build(),
                NS.builder().roleAssociations().build(),
                NS.builder().roleLevels().build(),
                NS.builder().actionLevels().build(),
                NS.builder().parkingCards().build()
        );
        resourceNameSpaces.forEach(resourceNameSpace -> {
            Query query = new Query(
                    Criteria.where(KRoleAssociation.accountNameSpace).is(accountNameSpace)
                            .and(KRoleAssociation.roleName).is(roleName)
                            .and(KRoleAssociation.resourceNameSpace).is(resourceNameSpace)
            );
            bulkOps.upsert(query, UpdateRoleAssociation.builder().resourceType(resourceNameSpace).build());
        });
        bulkOps.execute();
    }
}
