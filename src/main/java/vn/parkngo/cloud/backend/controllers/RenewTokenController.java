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
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.EndUserLoginResponse;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.Date;

@RequestMapping("/api/renew-token")
@RestController
public class RenewTokenController {
    @Autowired
    private Config config;

    @GetMapping()
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> renewToken() throws SafeException, JsonProcessingException, IllegalArgumentException, JWTCreationException {
        Authentication authentication = SecurityContextUtils.getAuthentication();
        Authentication refreshedAuthentication = new Authentication();
        refreshedAuthentication.setAccountId(authentication.getAccountId());
        refreshedAuthentication.setNameSpace(authentication.getNameSpace());
        refreshedAuthentication.setNameSpaceType(authentication.getNameSpaceType());
        refreshedAuthentication.setApiKey(authentication.getApiKey());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(refreshedAuthentication.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));
        EndUserLoginResponse result = new EndUserLoginResponse();
        result.setToken(token);
        return ResponseEntity.ok(BaseResponse.success(result));
    }

}
