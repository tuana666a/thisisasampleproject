package vn.parkngo.cloud.backend.configs;

import lombok.ToString;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Configuration
@ToString
public class Cfg {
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
    public static final int MAX_LEVEL = 100;
    public static final Set<String> hqAssignableRoleNames = new HashSet<>(Arrays.asList("GUEST", "MEMBER", "ADMIN"));
}
