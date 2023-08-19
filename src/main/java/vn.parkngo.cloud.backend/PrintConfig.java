package vn.parkngo.cloud.backend;

import vn.parkngo.cloud.backend.configs.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedList;
import java.util.List;

@Configuration
@Slf4j
public class PrintConfig implements CommandLineRunner {
    @Autowired
    private Config config;

    @Override
    public void run(String... args) {
        log.info("{}", config);
    }
}
