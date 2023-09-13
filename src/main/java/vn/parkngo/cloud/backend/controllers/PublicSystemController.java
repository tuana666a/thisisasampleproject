package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.LoginFailedException;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.SystemLoginResponse;
import vn.parkngo.cloud.backend.payloads.UserNameAndPasswordLoginRequest;
import vn.parkngo.cloud.backend.repositories.SimpleSystemAccountRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.utils.EncodeUtils;

import javax.validation.Valid;
import java.util.Date;

@RestController
@RequestMapping("/api/public/system")
@Validated
public class PublicSystemController {
    @Autowired
    private SimpleSystemAccountRepository simpleSystemAccountRepository;

    @Autowired
    private Config config;

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<SystemLoginResponse>> login(
            @Valid @RequestBody UserNameAndPasswordLoginRequest body
    ) throws JsonProcessingException, LoginFailedException {
        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = EncodeUtils.sha256().update(password).hex();

        SystemAccount account = simpleSystemAccountRepository.findByUsernameAndPassword(username, hashedPassword).orElseThrow(() -> new LoginFailedException());

        Authentication authentication = new Authentication();
        authentication.setNameSpace(NS.create().systemUsers(account.getId()));
        authentication.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(authentication.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        SystemLoginResponse result = new SystemLoginResponse();
        result.setId(String.valueOf(account.getId()));
        result.setUsername(account.getUsername());
        result.setToken(token);

        return ResponseEntity.ok(BaseResponse.success(result));
    }
}
