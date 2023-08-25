package vn.parkngo.cloud.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.mongodb.QueryExecutor;
import vn.parkngo.cloud.mongodb.requests.CriteriaRequest;

@Component
public class SetupQueryResolver implements CommandLineRunner {
    private @Autowired MongoTemplate mongoTemplate;

    @Override
    public void run(String... args) throws Exception {
        CriteriaRequest.DEFAULT_REGEX_OPTIONS = "i";
        QueryExecutor.DEFAULT_MONGO_TEMPLATE = mongoTemplate;
    }
}
