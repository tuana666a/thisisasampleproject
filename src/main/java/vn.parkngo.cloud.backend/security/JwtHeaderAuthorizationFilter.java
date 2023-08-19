package vn.parkngo.cloud.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import vn.parkngo.cloud.backend.exceptions.InvalidAuthenticationPrincipleException;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

public class JwtHeaderAuthorizationFilter extends OncePerRequestFilter {
    private final String secret;

    public JwtHeaderAuthorizationFilter(String secret) {
        this.secret = secret;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        try {
            String token = Optional.ofNullable(request.getHeader("Authorization")).orElse(request.getHeader("authorization"));
            if (token != null) {
                String subject = JWT.require(Algorithm.HMAC512(this.secret)).build().verify(token).getSubject();
                Authentication principle = Authentication.parse(subject);
                SecurityContextUtils.setAuthentication(principle);
            }
        } catch (JWTVerificationException | InvalidAuthenticationPrincipleException ignored) {
        } catch (Exception e) {
            logger.error(request.getMethod() + " " + request.getRequestURL(), e);
        }
        chain.doFilter(request, response);
    }
}
