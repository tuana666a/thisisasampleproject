package vn.parkngo.cloud.backend.controllers;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateVipQrBaseUrlRequest;
import vn.parkngo.cloud.backend.services.SettingService;

@RestController
@RequestMapping("/api")
@Validated
@Slf4j
public class SystemSettingsController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SettingService settingService;

    @PutMapping("/system/settings/vip-qr-base-url")
    public ResponseEntity<BaseResponse<?>> updateVipQrBaseUrl(@NotNull @RequestBody UpdateVipQrBaseUrlRequest body) {
        settingService.set("vipQrBaseUrl", body.getVipQrBaseUrl());
        return ResponseEntity.ok(BaseResponse.success());
    }

}
