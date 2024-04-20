package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.LoginFailedException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterRepository;
import vn.parkngo.cloud.backend.repositories.SimpleHeadquarterUserAccountRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SmsService;
import vn.parkngo.cloud.backend.utils.PasswordUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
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
    private @Autowired SmsService smsService;

    @PostMapping("/public/headquarters/login")
    public ResponseEntity<BaseResponse<HeadquarterUserLoginResponse>> login(
            @Valid @RequestBody UserNameAndPasswordLoginRequest body
    ) throws JsonProcessingException, LoginFailedException {

        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = PasswordUtils.hash(password);

        HeadquarterUserAccount account = simpleHeadquarterUserAccountRepository.findByUsernameAndPassword(username, hashedPassword)
                .orElseThrow(() -> new LoginFailedException());

        Principal principal = new Principal();
        principal.setAccountNameSpace(account.getRns());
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

    @GetMapping("/public/headquarters")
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

    @GetMapping("/public/headquarters/{headquarterId}")
    public ResponseEntity<BaseResponse<Headquarter>> findById(
            @NotBlank @NotNull @PathVariable("headquarterId") String headquarterId
    ) throws SafeException {
        Headquarter headquarter = simpleHeadquarterRepository.findById(headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId)));
        return ResponseEntity.ok(BaseResponse.success(headquarter));
    }

    @PostMapping("/public/headquarters/phone-number/login")
    public ResponseEntity<BaseResponse<HeadquarterUserLoginResponse>> phoneNumberLogin(
            @Valid @RequestBody PhoneNumberAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException {
        String phoneNumber = body.getPhoneNumber();
        String password = body.getPassword();
        String hashedPassword = PasswordUtils.hash(password);

        HeadquarterUserAccount account = mongoTemplate.findOne(new Query(
                Criteria.where(KHeadquarterUserAccount.phoneNumber).is(phoneNumber)
                        .and(KHeadquarterUserAccount.password).is(hashedPassword)
                        .and(KHeadquarterUserAccount.isDeleted).is(false)
        ), HeadquarterUserAccount.class);
        if (isNull(account)) throw new LoginFailedException();

        Principal principal = new Principal();
        principal.setAccountNameSpace(account.getRns());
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

    @PostMapping("/public/headquarters/phone-number/otp/login")
    public ResponseEntity<BaseResponse<String>> phoneNumberWithOtpLogin(
            @Valid @RequestBody PhoneNumberRequest body
    ) throws SafeException, JsonProcessingException {
        String phoneNumber = body.getPhoneNumber();
        HeadquarterUserAccount account = mongoTemplate.findOne(new Query(
                Criteria.where(KHeadquarterUserAccount.phoneNumber).is(phoneNumber)
        ), HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers().phoneNumbers(phoneNumber));
        String otp = AuthService.generateOTP(4);
        HeadquarterUserLoginRequest loginRequest = new HeadquarterUserLoginRequest();
        loginRequest.setHeadquarterUserAccountId(account.getId());
        loginRequest.setPhoneNumber(account.getPhoneNumber());
        loginRequest.setOtp(otp);
        smsService.sendSms(phoneNumber, otp);
        mongoTemplate.save(loginRequest);
        return ResponseEntity.ok(BaseResponse.success(loginRequest.getId()));
    }

    @PostMapping("/public/headquarters/login-requests/{reqId}/continue")
    public ResponseEntity<BaseResponse<?>> continueLoginRequest(
            @PathVariable("reqId") String reqId,
            @Valid @RequestBody OtpRequest body
    ) throws SafeException, JsonProcessingException {
        HeadquarterUserLoginRequest loginRequest = mongoTemplate.findById(reqId, HeadquarterUserLoginRequest.class);
        if (isNull(loginRequest)) throw new NotFoundException(reqId);
        if (loginRequest.getIsCompleted()) throw new SafeException("can't not use twice");
        String otp = body.getOtp();
        // TODO: check otp is correct
//        if (!Objects.equals(otp, body.getOtp())) return ResponseEntity.ok(BaseResponse.failed().message("otp is not correct"));
        String accountId = loginRequest.getHeadquarterUserAccountId();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        loginRequest.setIsCompleted(true);
        mongoTemplate.save(loginRequest);
        Principal principal = new Principal();
        principal.setAccountNameSpace(account.getRns());
        principal.setAccountId(account.getId());

        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(principal.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + cfg.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(cfg.JWT_SECRET));

        HeadquarterUserLoginResponse response = new HeadquarterUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/public/headquarters/forgot-password/phone-numbers/{phoneNumber}")
    // TODO: rate limit
    public ResponseEntity<BaseResponse<String>> forgotPasswordAndResetByPhoneNumber(@NotEmpty @PathVariable("phoneNumber") String phoneNumber) throws SafeException {
        HeadquarterUserAccount account = mongoTemplate.findOne(new Query(Criteria.where(KHeadquarterUserAccount.phoneNumber).is(phoneNumber)), HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers().phoneNumbers(phoneNumber));
        String otp = AuthService.generateOTP(4);
        HeadquarterUserResetPasswordRequest resetPasswordRequest = new HeadquarterUserResetPasswordRequest();
        resetPasswordRequest.setPhoneNumber(phoneNumber);
        resetPasswordRequest.setHeadquarterUserAccountId(account.getId());
        resetPasswordRequest.setOtp(otp);
        mongoTemplate.save(resetPasswordRequest);
        smsService.sendSms(phoneNumber, otp);
        return ResponseEntity.ok(BaseResponse.success(resetPasswordRequest.getId()));
    }

    @PostMapping("/public/headquarters/reset-password/{resetId}/continue")
    public ResponseEntity<BaseResponse<?>> continueResetPassword(@PathVariable("resetId") String resetId, @Valid @RequestBody ContinueResetPasswordRequest body) throws SafeException {
        HeadquarterUserResetPasswordRequest resetPasswordRequest = mongoTemplate.findById(resetId, HeadquarterUserResetPasswordRequest.class);
        if (isNull(resetPasswordRequest)) throw new NotFoundException(resetId);
        if (resetPasswordRequest.getIsCompleted()) throw new SafeException("can't not use twice");
        String otp = resetPasswordRequest.getOtp();
        // TODO: un comment "check otp is correct or not"
//        if (!Objects.equals(otp, body.getOtp())) return ResponseEntity.ok(BaseResponse.failed().message("otp is not correct"));
        String accountId = resetPasswordRequest.getHeadquarterUserAccountId();
        HeadquarterUserAccount account = mongoTemplate.findById(accountId, HeadquarterUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        String newHashedPassword = PasswordUtils.hash(body.getNewPassword());
        resetPasswordRequest.setIsCompleted(true);
        resetPasswordRequest.setNewPassword(newHashedPassword);
        mongoTemplate.save(resetPasswordRequest);
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KHeadquarterUserAccount.id).is(accountId)
        ), UpdateHeadquarterUserAccount.builder().password(newHashedPassword).build(), HeadquarterUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().headquarterUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }
}
