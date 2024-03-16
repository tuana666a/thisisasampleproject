package vn.parkngo.cloud.backend.on.startup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.configs.Cfg;

@Slf4j
@Component
@Profile("print-cfg")
public class PrintCfg implements CommandLineRunner {
    private @Autowired Cfg cfg;

    @Override
    public void run(String... args) {
        log.info("{}", cfg);
    }
}
