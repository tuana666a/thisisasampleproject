package vn.parkngo.cloud.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.security.AccessDeniedEntryPoint;
import vn.parkngo.cloud.backend.security.JwtHeaderFilter;
import vn.parkngo.cloud.backend.security.JwtHeaderFilterV2;
import vn.parkngo.cloud.backend.security.SoftwareAccountHeaderFilter;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, Cfg cfg, MongoTemplate mongoTemplate) throws Exception {
        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .cors()
                .and()
                .csrf().disable()
                .authorizeRequests()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/api/test/**").permitAll()
                .antMatchers("/swagger-resources/**", "/swagger-ui/**", "/v2/api-docs", "/webjars/**").permitAll()
                .antMatchers("/api/**").authenticated()
                .and()
                .exceptionHandling().authenticationEntryPoint(new AccessDeniedEntryPoint()).and()
                .addFilterAfter(new JwtHeaderFilter(cfg.JWT_SECRET), BasicAuthenticationFilter.class)
                .addFilterAfter(new JwtHeaderFilterV2(cfg.JWT_SECRET), JwtHeaderFilter.class)
                .addFilterAfter(new SoftwareAccountHeaderFilter(mongoTemplate), JwtHeaderFilterV2.class);
        return http.build();
    }
}
