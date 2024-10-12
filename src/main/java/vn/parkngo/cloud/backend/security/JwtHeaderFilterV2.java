package vn.parkngo.cloud.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.Principal;
import vn.parkngo.cloud.backend.services.AuthService;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import static java.util.Objects.isNull;

public class JwtHeaderFilterV2 extends OncePerRequestFilter {
    private final String secret;

    public JwtHeaderFilterV2(String secret) {
        this.secret = secret;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        try {
            String auth = Optional.ofNullable(request.getHeader("Authorization")).orElse(request.getHeader("authorization"));
            if (isNull(auth)) {
                chain.doFilter(request, response);
                return;
            }
            String[] parts = auth.split("\\s+");
            if (parts.length != 2) {
                chain.doFilter(request, response);
                return;
            }
            if (!Objects.equals(parts[0], "JWT")) {
                // other mechanism
                chain.doFilter(request, response);
                return;
            }
            String token = parts[1];
            String subject = JWT.require(Algorithm.HMAC512(this.secret)).build().verify(token).getSubject();
            Principal principal = Principal.parse(subject);
            AuthService.setCurrentPrincipal(principal);
        } catch (JWTVerificationException | SafeException ignored) {
        } catch (Exception e) {
            logger.error(request.getMethod() + " " + request.getRequestURL(), e);
        }
        chain.doFilter(request, response);
    }
}
