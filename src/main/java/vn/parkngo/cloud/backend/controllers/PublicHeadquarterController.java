package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.LoginFailedException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.Headquarter;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.HeadquarterUserLoginResponse;
import vn.parkngo.cloud.backend.payloads.UserNameAndPasswordLoginRequest;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.security.Principal;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/public/headquarters")
@Validated
public class PublicHeadquarterController {
    @Autowired
    private SimpleHeadquarterUserAccountRepository simpleHeadquarterUserAccountRepository;

    @Autowired
    private Cfg cfg;

    @Autowired
    private SimpleHeadquarterRepository simpleHeadquarterRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<HeadquarterUserLoginResponse>> login(
            @Valid @RequestBody UserNameAndPasswordLoginRequest body
    ) throws JsonProcessingException, LoginFailedException {

        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = PasswordUtils.hash(password);

        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByUsernameAndPassword(username, hashedPassword)
                .orElseThrow(() -> new LoginFailedException());

        Principal principal = new Principal();
        principal.setAccountNameSpace(NS.builder().headquarters(account.getHeadquarterId()).accounts(account.getId()).build());
        principal.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(principal.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + cfg.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(cfg.JWT_SECRET));

        HeadquarterUserLoginResponse result = new HeadquarterUserLoginResponse();
        result.setId(String.valueOf(account.getId()));
        result.setUsername(account.getUsername());
        result.setToken(token);
        result.setHeadquarterId(String.valueOf(account.getHeadquarterId()));
        result.setName(account.getName());
        result.setFullName(account.getFullName());
        result.setEmail(account.getEmail());

        return ResponseEntity.ok(BaseResponse.success(result));
    }

    @GetMapping()
    public ResponseEntity<BaseResponse<List<Headquarter>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) {
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<Headquarter> headquarters = new QueryExecutor<>(mongoTemplate, Headquarter.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(headquarters));
    }

    @GetMapping("/{headquarterId}")
    public ResponseEntity<BaseResponse<Headquarter>> findById(
            @NotBlank @NotNull @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        Headquarter headquarter = simpleHeadquarterRepository.findById(headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId)));
        return ResponseEntity.ok(BaseResponse.success(headquarter));
    }
}
