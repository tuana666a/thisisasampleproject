package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.models.Settings;
import vn.parkngo.cloud.backend.models.UpdateSettings;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateVipQrBaseUrlRequest;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/system")
@Validated
@Slf4j
public class SystemSettingsController {
    private @Autowired MongoTemplate mongoTemplate;

    @PutMapping("/settings/vip-qr-base-url")
    public ResponseEntity<BaseResponse<?>> updateVipQrBaseUrl(@NotNull @RequestBody UpdateVipQrBaseUrlRequest body) {
        mongoTemplate.updateFirst(new Query(), UpdateSettings.builder().vipQrBaseUrl(body.getVipQrBaseUrl()).build(), Settings.class);
        return ResponseEntity.ok(BaseResponse.success());
    }

}
