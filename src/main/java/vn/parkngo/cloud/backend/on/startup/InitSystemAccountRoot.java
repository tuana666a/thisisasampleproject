package vn.parkngo.cloud.backend.on.startup;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.UpdateResult;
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
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class InitSystemAccountRoot implements CommandLineRunner {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired Cfg cfg;

    @Override
    public void run(String... args) throws Exception {
        String username = "root";
        String roleName = "ROOT";
        List<SystemAccount> existedAccounts = mongoTemplate.find(new Query(Criteria.where(KSystemAccount.username).is(username)), SystemAccount.class);
        if (existedAccounts.size() >= 2) {
            throw new Exception("There are more than two root accounts, please go into the database and delete it manually");
        }

        SystemAccount account;
        if (existedAccounts.isEmpty()) {
            account = new SystemAccount();
            account.setCreatedAt(System.currentTimeMillis());
            log.info("create system account: root: " + account.getId());
        } else {
            account = existedAccounts.get(0);
            log.info("existing system account: root: " + account.getId());
        }

        account.setUsername(username);
        account.setPassword(PasswordUtils.hash(cfg.INIT_ROOT_SYSTEM_ACCOUNT_PASSWORD));
        account.setUpdatedAt(System.currentTimeMillis());
        mongoTemplate.save(account);

        UpdateResult updateResult = mongoTemplate.upsert(new Query(Criteria.where(KRoleDefinition.id).is(roleName)),
                UpdateRoleDefinition.builder().allowActionNames("List,Get,Put,Post,Delete").build(),
                RoleDefinition.class);

        BulkOperations roleAssociationBulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, RoleAssociation.class);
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
            association.setPrincipal(accountNameSpace);
            association.setResource(resourceNameSpace);
            Query q = new Query(Criteria.where(KRoleAssociation.principal).is(accountNameSpace).and(KRoleAssociation.resource).is(resourceNameSpace));
            roleAssociationBulkOps.upsert(q, UpdateRoleAssociation.builder().roleNames("ROOT").build());
        }
        BulkWriteResult bulkResult = roleAssociationBulkOps.execute();
    }
}
