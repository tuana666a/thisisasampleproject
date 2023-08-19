package vn.parkngo.cloud.backend;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import vn.parkngo.cloud.backend.models.Settings;
import vn.parkngo.cloud.backend.services.SettingsService;

@Configuration
@Slf4j
public class InitSettings implements CommandLineRunner {
    private @Autowired SettingsService settingsService;

    @Override
    public void run(String... args) throws Exception {
        Settings settings = settingsService.init();
        log.info("{}", settings);
    }
}
