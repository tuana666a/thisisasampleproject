package vn.parkngo.cloud.backend.on.startup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.models.Settings;

import java.util.LinkedList;

import static java.util.Objects.isNull;

@Slf4j
@Component
public class InitSettings implements CommandLineRunner {
    private @Autowired MongoTemplate mongoTemplate;

    @Override
    public void run(String... args) throws Exception {
        boolean isNeedToSave = false;
        Settings settings = mongoTemplate.findOne(new Query(), Settings.class);
        if (isNull(settings)) {
            settings = new Settings();
            isNeedToSave = true;
        }
        if (isNull(settings.getBaseUrl())) {
            settings.setBaseUrl("");
            isNeedToSave = true;
        }
        if (isNull(settings.getVipQrBaseUrl())) {
            settings.setVipQrBaseUrl("");
            isNeedToSave = true;
        }
        if (settings.getAvailableLanguages() == null) {
            settings.setAvailableLanguages(new LinkedList<>());
            isNeedToSave = true;
        }
        if (isNeedToSave) {
            log.info("Save: {}", settings);
            mongoTemplate.save(settings);
        }
    }
}
