package vn.parkngo.cloud.backend.on.startup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.services.AuthService;

@Slf4j
@Component
public class PrepareAuthorization implements CommandLineRunner {
    private @Autowired AuthService authService;

    @Override
    public void run(String... args) throws Exception {
        log.info("Prepare authorization");
        authService.setRoleLevel("ROOT", Cfg.MAX_LEVEL);
        authService.setActionLevel("auth:SetLevel", Cfg.MAX_LEVEL);
    }
}
