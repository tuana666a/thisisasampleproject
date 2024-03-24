package vn.parkngo.cloud.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.CommonKey;
import vn.parkngo.cloud.backend.models.Setting;

import static java.util.Objects.isNull;

@Service
public class SettingService {
    private @Autowired MongoTemplate mongoTemplate;

    public void set(String key, String value) {
        Setting setting = mongoTemplate.findOne(new Query(Criteria.where(CommonKey._id).is(key)), Setting.class);
        if (isNull(setting)) {
            mongoTemplate.save(new Setting(key, value));
            return;
        }
        setting.setValue(value);
        mongoTemplate.save(setting);
    }

    public String get(String key) {
        Setting setting = mongoTemplate.findOne(new Query(Criteria.where(CommonKey._id).is(key)), Setting.class);
        if (isNull(setting)) {
            return null;
        }
        return setting.getValue();
    }
}
