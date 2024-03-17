package vn.parkngo.cloud.backend.on.startup;

import com.tuana9a.spring.data.mongodb.CriteriaPart;
import com.tuana9a.spring.data.mongodb.Opts;
import com.tuana9a.spring.data.mongodb.ToolBox;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.RoleAssociation;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.models.UpdateRoleAssociation;
import vn.parkngo.cloud.backend.models.UpdateSystemAccount;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.EncodeUtils;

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
        List<SystemAccount> accounts = new QueryExecutor<>(mongoTemplate, SystemAccount.class)
                .addCriteriaPart(UpdateSystemAccount.username, com.tuana9a.spring.data.mongodb.Config.EQ, "root")
                .find();
        SystemAccount account = null;
        if (accounts.isEmpty()) {
            account = new SystemAccount();
            account.setUsername("root");
            account.setPassword(EncodeUtils.sha256().update(cfg.INIT_SYSTEM_ROOT_PASSWORD).hex());
            account.setCreatedAt(System.currentTimeMillis());
            isNeedToSave = true;
        }
        if (accounts.size() == 1) {
            account = accounts.get(0);
        }
        if (accounts.size() >= 2) {
            throw new SafeException("found two system user root accounts");
        }
        String hashedPassword = EncodeUtils.sha256().update(cfg.INIT_SYSTEM_ROOT_PASSWORD).hex();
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
            List<CriteriaPart> parts = Arrays.asList(
                    new CriteriaPart(UpdateRoleAssociation.accountNameSpace, com.tuana9a.spring.data.mongodb.Config.EQ, accountNameSpace),
                    new CriteriaPart(UpdateRoleAssociation.roleName, com.tuana9a.spring.data.mongodb.Config.EQ, "ROOT"),
                    new CriteriaPart(UpdateRoleAssociation.resourceNameSpace, com.tuana9a.spring.data.mongodb.Config.EQ, resourceNameSpace)
            );
            bulkOps.upsert(new Query(ToolBox.buildCriteria(parts, Opts.DEFAULT)), UpdateRoleAssociation.builder().resourceType(resourceNameSpace).build());
        });
        bulkOps.execute();
    }
}
