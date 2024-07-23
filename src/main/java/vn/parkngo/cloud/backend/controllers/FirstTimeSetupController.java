package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.services.SettingService;

@RestController
@RequestMapping("/api")
@Profile("first-time-setup")
@Slf4j
public class FirstTimeSetupController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired Cfg cfg;
    private @Autowired SettingService settingService;

    @GetMapping("/public/init-settings")
    public ResponseEntity<BaseResponse<?>> initSettings() {
        settingService.set("vipQrBaseUrl", "");
        return ResponseEntity.ok(BaseResponse.success());
    }
}
