package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.mongo.qrisolver.configs.SupportedOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserNotification;
import vn.parkngo.cloud.backend.models.KEndUserNotification;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EndUserNotificationController {
    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping("/end-users/current/notifications")
    public ResponseEntity<BaseResponse<List<EndUserNotification>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();


        List<EndUserNotification> notifications = new QueryExecutor<>(mongoTemplate, EndUserNotification.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KEndUserNotification.endUserAccountId)
                .addQuery(KEndUserNotification.endUserAccountId, SupportedOperator.EQ, accountId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(notifications));
    }
}
