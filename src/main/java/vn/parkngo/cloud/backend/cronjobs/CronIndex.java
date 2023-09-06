package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Profile("cronjob")
@Slf4j
@Component
public class CronIndex {
    @PostConstruct
    private void imAlive() {
        log.info("loaded: cronjob");
    }
}
