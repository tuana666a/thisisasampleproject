package vn.parkngo.cloud.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.parkngo.cloud.backend.exceptions.BadAuthException;
import vn.parkngo.cloud.backend.models.Principal;
import vn.parkngo.cloud.backend.services.AuthService;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

import static java.util.Objects.isNull;

public class JwtCookieFilter extends OncePerRequestFilter {
    private final String secret;

    public JwtCookieFilter(String secret) {
        this.secret = secret;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        try {
            Cookie[] cookies = request.getCookies();
            if (isNull(cookies)) {
                chain.doFilter(request, response);
                return;
            }
            String token = null;
            for (Cookie cookie : cookies) {
                if (Objects.equals(cookie.getName(), "jwt")) {
                    token = cookie.getValue();
                    break;
                }
            }
            if (isNull(token)) {
                chain.doFilter(request, response);
                return;
            }
            String subject = JWT.require(Algorithm.HMAC512(this.secret)).build().verify(token).getSubject();
            Principal principal = Principal.parse(subject);
            AuthService.setCurrentPrincipal(principal);
        } catch (JWTVerificationException | BadAuthException ignored) {
        } catch (Exception e) {
            logger.error(request.getMethod() + " " + request.getRequestURL(), e);
        }
        chain.doFilter(request, response);
    }
}
