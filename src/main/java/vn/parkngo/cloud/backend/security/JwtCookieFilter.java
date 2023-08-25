package vn.parkngo.cloud.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.parkngo.cloud.backend.exceptions.InvalidAuthenticationPrincipleException;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class JwtCookieFilter extends OncePerRequestFilter {
    private final String secret;

    public JwtCookieFilter(String secret) {
        this.secret = secret;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        try {
            Cookie[] cookies = request.getCookies();
            if (cookies == null) return;
            for (Cookie cookie : cookies) {
                if (!cookie.getName().equals("token")) continue;
                String token = cookie.getValue();
                if (token == null) return;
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
