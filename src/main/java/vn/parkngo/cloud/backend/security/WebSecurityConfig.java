package vn.parkngo.cloud.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import vn.parkngo.cloud.backend.configs.Cfg;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, Cfg cfg, MongoTemplate mongoTemplate) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/api/test/**").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(exp -> exp.authenticationEntryPoint(new UnauthorizationEntryPoint()))
                .addFilterAfter(new JwtHeaderFilter(cfg.JWT_SECRET), BasicAuthenticationFilter.class)
                .addFilterAfter(new JwtHeaderFilterV2(cfg.JWT_SECRET), JwtHeaderFilter.class)
                .addFilterAfter(new SoftwareAccountHeaderFilter(mongoTemplate), JwtHeaderFilterV2.class);
        return http.build();
    }
}
