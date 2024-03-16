package vn.parkngo.cloud.backend.on.startup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.models.Settings;

@Slf4j
@Component
@Profile("print-settings")
public class PrintSettings implements CommandLineRunner {
    private @Autowired MongoTemplate mongoTemplate;

    @Override
    public void run(String... args) throws Exception {
        log.info("{}", mongoTemplate.findOne(new Query(), Settings.class));
    }
}
