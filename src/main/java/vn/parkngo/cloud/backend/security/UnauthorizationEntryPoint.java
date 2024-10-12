package vn.parkngo.cloud.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import vn.parkngo.cloud.backend.payloads.BaseResponse;

import java.io.IOException;

import static vn.parkngo.cloud.backend.utils.JsonUtils.toJson;

public class UnauthorizationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, AuthenticationException e) throws IOException {
        httpServletResponse.setContentType("application/json; charset=utf-8");
        httpServletResponse.setStatus(HttpServletResponse.SC_OK);
        httpServletResponse.getWriter().println(toJson(BaseResponse.failed().message("UNAUTHORIZED").code(401)));
    }
}
