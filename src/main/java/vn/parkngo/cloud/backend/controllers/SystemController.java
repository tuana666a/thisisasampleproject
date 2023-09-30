package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.models.Settings;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateVipQrBaseUrlRequest;
import vn.parkngo.cloud.backend.services.PermissionService;
import vn.parkngo.cloud.backend.services.SettingsService;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/system")
@Validated
@Slf4j
public class SystemController {
    private @Autowired SettingsService settingsService;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired PermissionService permissionService;

    @PutMapping("/settings/vip-qr-base-url")
    public ResponseEntity<BaseResponse<Settings>> updateSettings(@NotNull @RequestBody UpdateVipQrBaseUrlRequest body) {
        Settings settings = settingsService.load();
        settings.setVipQrBaseUrl(body.getVipQrBaseUrl());
        Settings savedSettings = settingsService.save(settings);
        return ResponseEntity.ok(BaseResponse.success(savedSettings));
    }

}
