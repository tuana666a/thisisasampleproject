package vn.parkngo.cloud.backend;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.models.QSystemAccount;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.repositories.SimpleSystemAccountRepository;
import vn.parkngo.cloud.backend.services.SettingsService;
import vn.parkngo.cloud.backend.utils.EncodeUtils;

import java.util.Objects;

@Slf4j
@Component
public class OnStartup {
    @Bean
    @Profile("print-config")
    public CommandLineRunner printConfig(Config config) {
        return (String... args) -> log.info("{}", config);
    }

    @Bean
    @Profile("print-settings")
    public CommandLineRunner printSettings(SettingsService settingsService) {
        return (String... args) -> log.info("{}", settingsService.load());
    }

    @Bean
    public CommandLineRunner setupQueryResolver() {
        return (String... args) -> ai.techpro.springframework.data.mongodb.query.Config.DEFAULT_REGEX_OPTIONS = "i";
    }

    @Bean
    public CommandLineRunner prepareSystemRootAccount(Config config, SimpleSystemAccountRepository simpleSystemAccountRepository) {
        return (String... args) -> {
            log.info("Prepare system root account");
            boolean isNeedToSave = false;
            SystemAccount account = simpleSystemAccountRepository.findOne(QSystemAccount.systemAccount.username.eq("root")).orElse(null);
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
                log.info("Reset system root account password: {}", config.INIT_SYSTEM_ROOT_PASSWORD);
                account = simpleSystemAccountRepository.save(account);
            }
            // TODO: add highest permissions to system root account
        };
    }
}
