package vn.parkngo.cloud.backend;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.constants.PermissionType;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimplePermissionRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSystemAccountRepository;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.services.SettingsService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;

import java.util.Objects;

@Slf4j
@Component
public class OnStartup implements CommandLineRunner {
    private @Autowired SettingsService settingsService;
    private @Autowired Config config;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleSystemAccountRepository simpleSystemAccountRepository;
    private @Autowired SimplePermissionRepository simplePermissionRepository;

    private void printConfig() {
        log.info("{}", config);
    }

    private void printSettings() {
        Settings settings = settingsService.init();
        log.info("{}", settings);
    }

    private void setupQueryResolver() {
        CriteriaBuilder.DEFAULT_REGEX_OPTIONS = "i";
        QueryExecutor.DEFAULT_TEMPLATE = mongoTemplate;
    }

    private void initSystemRootAccount() {
        QSystemAccount q = QSystemAccount.systemAccount;
        boolean isNeedToSave = false;
        SystemAccount account = simpleSystemAccountRepository.findOne(q.username.eq("root")).orElse(null);
        if (account == null) {
            account = new SystemAccount();
            account.setUsername("root");
            account.setPassword(EncodeUtils.sha256().update(config.INIT_SYSTEM_ROOT_PASSWORD).hex());
            account.setCreatedAt(System.currentTimeMillis());
            isNeedToSave = true;
        }
        String hashedPassword = EncodeUtils.sha256().update(config.INIT_SYSTEM_ROOT_PASSWORD).hex();
        if (!Objects.equals(account.getPassword(), hashedPassword)) {
            account.setPassword(hashedPassword);
            isNeedToSave = true;
        }
        if (isNeedToSave) {
            log.info("Reset system root account with password: {}", config.INIT_SYSTEM_ROOT_PASSWORD);
            account = simpleSystemAccountRepository.save(account);
        }
        QPermission qPermission = QPermission.permission;
        Permission permission = null;
        for (Permission p : simplePermissionRepository.findAll(qPermission.accountNameSpace.eq(PermissionService.createAccountNS(account).build()))) {
            if (Objects.equals(p.getResource(), ".*") && Objects.equals(p.getAction(), ".*")) {
                permission = p;
            }
        }
        if (permission == null) {
            Permission a = new Permission();
            a.setAccountNameSpace(PermissionService.createAccountNS(account).build());
            a.setAccountId(String.valueOf(account.getId()));
            a.setResource(".*");
            a.setAction(".*");
            a.setType(PermissionType.REGEX);
            simplePermissionRepository.save(a);
        }
    }

    private void setRuntimeMongoTemplate() {
        Runtime.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) {
        printConfig();
        setupQueryResolver();
        printSettings();
        initSystemRootAccount();
        setRuntimeMongoTemplate();
    }
}
