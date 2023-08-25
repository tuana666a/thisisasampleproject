package vn.parkngo.cloud.backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.configs.Config;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@RestController
public class IndexController {
    @GetMapping
    public ResponseEntity<String> startupAt() {
        return ResponseEntity.ok(Config.STARTUP_AT.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())));
    }
}
