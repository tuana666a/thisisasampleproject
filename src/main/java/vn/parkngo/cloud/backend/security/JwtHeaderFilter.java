package vn.parkngo.cloud.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.parkngo.cloud.backend.exceptions.BadAuthException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

import static java.util.Objects.isNull;

public class JwtHeaderFilter extends OncePerRequestFilter {
    private final String secret;

    public JwtHeaderFilter(String secret) {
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
            if (parts.length != 1) {
                chain.doFilter(request, response);
                return;
            }
            String token = parts[0];
            String subject = JWT.require(Algorithm.HMAC512(this.secret)).build().verify(token).getSubject();
            Authentication authentication = Authentication.parse(subject);
            SecurityContextUtils.setAuthentication(authentication);
        } catch (JWTVerificationException | SafeException ignored) {
        } catch (Exception e) {
            logger.error(request.getMethod() + " " + request.getRequestURL(), e);
        }
        chain.doFilter(request, response);
    }
}
