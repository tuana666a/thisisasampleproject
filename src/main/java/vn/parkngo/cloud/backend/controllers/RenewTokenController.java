package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.EndUserLoginResponse;
import vn.parkngo.cloud.backend.security.Principal;
import vn.parkngo.cloud.backend.services.AuthService;

import java.util.Date;

@RequestMapping("/api/renew-token")
@RestController
public class RenewTokenController {
    @Autowired
    private Cfg cfg;

    @GetMapping()
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> renewToken() throws SafeException, JsonProcessingException, IllegalArgumentException, JWTCreationException {
        Principal principal = AuthService.getCurrentPrincipal();
        Principal refreshedPrincipal = new Principal();
        refreshedPrincipal.setAccountId(principal.getAccountId());
        refreshedPrincipal.setAccountNameSpace(principal.getAccountNameSpace());
        refreshedPrincipal.setAccountNameSpaceType(principal.getAccountNameSpaceType());
        refreshedPrincipal.setApiKey(principal.getApiKey());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(refreshedPrincipal.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + cfg.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(cfg.JWT_SECRET));
        EndUserLoginResponse result = new EndUserLoginResponse();
        result.setToken(token);
        return ResponseEntity.ok(BaseResponse.success(result));
    }

}
