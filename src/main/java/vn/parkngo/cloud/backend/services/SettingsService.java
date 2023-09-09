package vn.parkngo.cloud.backend.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.parkngo.cloud.backend.models.Settings;

import java.util.LinkedList;
import java.util.Random;
import java.util.UUID;

import static java.util.Objects.isNull;

@Service
@Slf4j
public class SettingsService {
    private @Autowired MongoTemplate mongoTemplate;

    public Settings init() {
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
        if (!StringUtils.hasText(settings.getInitDataRootAccountPassword())) {
            settings.setInitDataRootAccountPassword(String.valueOf(System.currentTimeMillis()));
            isNeedToSave = true;
        }
        if (isNull(settings.getInitDataRootAllowPageCodes())) {
            settings.setInitDataRootAllowPageCodes("");
            isNeedToSave = true;
        }
        if (isNull(settings.getInitDataRootDefaultPageCode())) {
            settings.setInitDataRootDefaultPageCode("");
            isNeedToSave = true;
        }
        if (isNeedToSave) {
            log.info("Save: {}", settings);
            settings = mongoTemplate.save(settings);
        }
        return settings;
    }

    public Settings load() {
        return mongoTemplate.findOne(new Query(), Settings.class);
    }

    public Settings save(Settings settings) {
        return mongoTemplate.save(settings);
    }
}
