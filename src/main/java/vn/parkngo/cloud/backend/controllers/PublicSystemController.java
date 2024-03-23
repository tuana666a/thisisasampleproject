package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.LoginFailedException;
import vn.parkngo.cloud.backend.models.SystemAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.SystemLoginResponse;
import vn.parkngo.cloud.backend.payloads.UserNameAndPasswordLoginRequest;
import vn.parkngo.cloud.backend.repositories.SimpleSystemAccountRepository;
import vn.parkngo.cloud.backend.security.Principal;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import javax.validation.Valid;
import java.util.Date;

@RestController
@RequestMapping("/api/public/system")
@Validated
public class PublicSystemController {
    @Autowired
    private SimpleSystemAccountRepository simpleSystemAccountRepository;

    @Autowired
    private Cfg cfg;

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody UserNameAndPasswordLoginRequest body,
            @RequestParam(value = "isTokenOnly", defaultValue = "false") boolean isTokenOnly
    ) throws JsonProcessingException, LoginFailedException {
        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = PasswordUtils.hash(password);

        SystemAccount account = simpleSystemAccountRepository.findByUsernameAndPassword(username, hashedPassword).orElseThrow(() -> new LoginFailedException());

        Principal principal = new Principal();
        principal.setAccountNameSpace(NS.builder().systemUsers(account.getId()).build());
        principal.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(principal.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + cfg.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(cfg.JWT_SECRET));

        SystemLoginResponse result = new SystemLoginResponse();
        result.setId(String.valueOf(account.getId()));
        result.setUsername(account.getUsername());
        result.setToken(token);

        if (isTokenOnly) return ResponseEntity.ok(token);
        return ResponseEntity.ok(BaseResponse.success(result));
    }
}
