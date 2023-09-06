package vn.parkngo.cloud.backend.configs;

import lombok.ToString;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
@ToString
public class Config {
    public static final LocalDateTime STARTUP_AT = LocalDateTime.now();

    @Value("${server.address}")
    public String SERVER_ADDRESS;

    @Value("${server.port}")
    public int PORT = 8080;

    @Value("${app.db.read_limit}")
    public int DB_READ_LIMIT = 10;

    @Value("${spring.data.mongodb.database}")
    public String DATABASE_NAME;

    @Value("${spring.data.mongodb.uri}")
    public String MONGODB_URI;

    @Value("${springfox.documentation.enabled}")
    public Boolean SWAGGER_ENABLED;

    @Value("#{'${app.cors.allowed_origins}'.split(',')}")
    public String[] ALLOWED_ORIGINS;

    @Value("${app.jwt.secret}")
    public String JWT_SECRET;

    @Value("${app.jwt.duration}")
    public int JWT_DURATION_MS;

    @Value("${app.init.system_root_password}")
    public String INIT_SYSTEM_ROOT_PASSWORD;

    @Value("${spring.profiles.active}")
    public String ACTIVE_PROFILE;
}
