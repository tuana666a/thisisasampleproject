package vn.parkngo.cloud.backend;

import com.tuana9a.merij.QueryExecutor;
import com.tuana9a.merij.requests.CriteriaRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
public class SetupMerij implements CommandLineRunner {
    private @Autowired MongoTemplate mongoTemplate;

    @Override
    public void run(String... args) throws Exception {
        CriteriaRequest.DEFAULT_REGEX_OPTIONS = "i";
        QueryExecutor.DEFAULT_MONGO_TEMPLATE = mongoTemplate;
    }
}
