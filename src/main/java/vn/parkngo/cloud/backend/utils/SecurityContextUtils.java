package vn.parkngo.cloud.backend.utils;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import vn.parkngo.cloud.backend.exceptions.ForbiddenException;
import vn.parkngo.cloud.backend.security.Authentication;

public class SecurityContextUtils {
    public static Authentication getAuthentication() throws ForbiddenException {
        try {
            return (Authentication) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        } catch (ClassCastException e) {
            throw new ForbiddenException("CLASS_CAST_EXCEPTION");
        }
    }

    public static void setAuthentication(Authentication authentication) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(authentication, null, null)); /* must have 3 params in constructor to set authenticated = true */
    }
}
