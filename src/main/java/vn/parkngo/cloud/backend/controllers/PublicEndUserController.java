package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.mongodb.client.result.UpdateResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Cfg;
import vn.parkngo.cloud.backend.constants.EndUserLevel;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.*;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountPreferenceRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.SmsService;
import vn.parkngo.cloud.backend.utils.EndUserPreferenceUtils;
import vn.parkngo.cloud.backend.utils.PasswordUtils;
import vn.parkngo.cloud.backend.utils.ResourceNamespaceUtils;
import vn.parkngo.cloud.backend.validations.NotInBlackListUsername;

import java.util.Date;
import java.util.Objects;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@RestController()
@RequestMapping("/api")
@Validated
public class PublicEndUserController {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserAccountPreferenceRepository simpleEndUserAccountPreferenceRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private Cfg cfg;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SmsService smsService;
    private @Autowired AuthService authService;

    @PostMapping("/public/end-users/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> login(
            @Valid @RequestBody UserNameAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException, IllegalArgumentException, JWTCreationException {
        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = PasswordUtils.hash(password);

        EndUserAccount account = mongoTemplate.findOne(new Query(
                Criteria.where(KEndUserAccount.username).is(username)
                        .and(KEndUserAccount.password).is(hashedPassword)
                        .and(KEndUserAccount.isDeleted).is(false)
        ), EndUserAccount.class);
        if (isNull(account)) throw new LoginFailedException();

        EndUserAccountPreference preference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(account.getId())
                .orElse(EndUserPreferenceUtils.createWithAccountId(account.getId()));

        Principal principal = new Principal();
        principal.setAccountNameSpace(account.getRns());
        principal.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(principal.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + cfg.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(cfg.JWT_SECRET));

        EndUserLoginResponse response = new EndUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        response.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/public/end-users/phone-number/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> phoneNumberLogin(
            @Valid @RequestBody PhoneNumberAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException {

        String phoneNumber = body.getPhoneNumber();
        String password = body.getPassword();
        String hashedPassword = PasswordUtils.hash(password);

        EndUserAccount account = mongoTemplate.findOne(new Query(
                Criteria.where(KEndUserAccount.phoneNumber).is(phoneNumber)
                        .and(KEndUserAccount.password).is(hashedPassword)
                        .and(KEndUserAccount.isDeleted).is(false)
        ), EndUserAccount.class);
        if (isNull(account)) throw new LoginFailedException();

        EndUserAccountPreference preference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(account.getId())
                .orElse(EndUserPreferenceUtils.createWithAccountId(account.getId()));

        Principal principal = new Principal();
        principal.setAccountNameSpace(account.getRns());
        principal.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(principal.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + cfg.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(cfg.JWT_SECRET));

        EndUserLoginResponse response = new EndUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        response.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/public/end-users/phone-number/otp/login")
    public ResponseEntity<BaseResponse<String>> phoneNumberWithOtpLogin(
            @Valid @RequestBody PhoneNumberRequest body
    ) throws SafeException, JsonProcessingException {
        String phoneNumber = body.getPhoneNumber();
        EndUserAccount account = mongoTemplate.findOne(new Query(
                Criteria.where(KEndUserAccount.phoneNumber).is(phoneNumber)
        ), EndUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().endUsers().phoneNumbers(phoneNumber));
        String otp = authService.generateOTP(4);
        EndUserLoginRequest loginRequest = new EndUserLoginRequest();
        loginRequest.setEndUserAccountId(account.getId());
        loginRequest.setPhoneNumber(account.getPhoneNumber());
        loginRequest.setOtp(otp);
        smsService.sendSms(phoneNumber, otp);
        mongoTemplate.save(loginRequest);
        return ResponseEntity.ok(BaseResponse.success(loginRequest.getId()));
    }

    @PostMapping("/public/end-users/login-requests/{reqId}/continue")
    public ResponseEntity<BaseResponse<?>> continueLoginRequest(
            @PathVariable("reqId") String reqId,
            @Valid @RequestBody OtpRequest body
    ) throws SafeException, JsonProcessingException {
        EndUserLoginRequest loginRequest = mongoTemplate.findById(reqId, EndUserLoginRequest.class);
        if (isNull(loginRequest)) throw new NotFoundException(reqId);
        if (loginRequest.getIsCompleted()) throw new SafeException("can't not use twice");
        if (!Objects.equals(body.getOtp(), body.getOtp())) return ResponseEntity.ok(BaseResponse.failed().message("otp is not correct"));
        String accountId = loginRequest.getEndUserAccountId();
        EndUserAccount account = mongoTemplate.findById(accountId, EndUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().endUsers(accountId));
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
        EndUserAccountPreference preference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(account.getId())
                .orElse(EndUserPreferenceUtils.createWithAccountId(account.getId()));
        EndUserLoginResponse response = new EndUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        response.setLanguage(preference.getLanguage());
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/public/end-users/email/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> emailLogin(
            @Valid @RequestBody EmailAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException {
        String email = body.getEmail();
        String password = body.getPassword();
        String hashedPassword = PasswordUtils.hash(password);

        EndUserAccount account = mongoTemplate.findOne(new Query(
                Criteria.where(KEndUserAccount.email).is(email)
                        .and(KEndUserAccount.password).is(hashedPassword)
                        .and(KEndUserAccount.isDeleted).is(false)
        ), EndUserAccount.class);
        if (isNull(account)) throw new LoginFailedException();

        EndUserAccountPreference preference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(account.getId())
                .orElse(EndUserPreferenceUtils.createWithAccountId(account.getId()));

        Principal principal = new Principal();
        principal.setAccountNameSpace(account.getRns());
        principal.setAccountId(account.getId());

        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(principal.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + cfg.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(cfg.JWT_SECRET));

        EndUserLoginResponse response = new EndUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        response.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/public/end-users/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> signup(
            @Valid @RequestBody @NotInBlackListUsername SignupWithUserNameAndPasswordRequest body
    ) throws UsernameTakenException {
        String username = body.getUsername();

        if (nonNull(mongoTemplate.findOne(new Query(Criteria.where(KEndUserAccount.username).is(username)), EndUserAccount.class))) {
            throw new UsernameTakenException(username);
        }

        EndUserAccount account = new EndUserAccount();
        account.setRns(ResourceNamespaceUtils.generateEndUserAccountNS(account.getId()));
        account.setUsername(username);
        account.setPassword(PasswordUtils.hash(body.getPassword()));
        account.setCreatedAt(System.currentTimeMillis());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);
        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/public/end-users/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> phoneNumberSignup(@Valid @RequestBody SignupWithPhoneNumberRequest body) throws Exception {
        String phoneNumber = body.getPhoneNumber();

        if (simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ExistedException(NS.builder().phoneNumbers(phoneNumber));
        }

        EndUserAccount account = new EndUserAccount();
        account.setRns(ResourceNamespaceUtils.generateEndUserAccountNS(account.getId()));
        account.setPhoneNumber(phoneNumber);
        account.setPassword(PasswordUtils.hash(body.getPassword()));
        account.setCreatedAt(System.currentTimeMillis());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);
        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/public/end-users/email/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> emailSignup(
            @Valid @RequestBody SignupWithEmailRequest body
    ) throws SafeException {
        String email = body.getEmail();

        if (simpleEndUserAccountRepository.existsByEmail(email)) {
            throw new ExistedException(NS.builder().emails(email));
        }

        EndUserAccount account = new EndUserAccount();
        account.setRns(ResourceNamespaceUtils.generateEndUserAccountNS(account.getId()));
        account.setEmail(email);
        account.setPassword(PasswordUtils.hash(body.getPassword()));
        account.setCreatedAt(System.currentTimeMillis());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);

        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/public/end-users/headquarters/{headquarterId}/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> headquarterPhoneNumberSignup(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody SignupWithPhoneNumberAndAddressAndNameAndEmailRequest body
    ) throws SafeException {
        String phoneNumber = body.getPhoneNumber();

        if (simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ExistedException(NS.builder().phoneNumbers(phoneNumber));
        }

        EndUserAccount account = new EndUserAccount();
        account.setRns(ResourceNamespaceUtils.generateEndUserAccountNS(account.getId()));
        account.setPhoneNumber(phoneNumber);
        account.setName(body.getName());
        account.setAddress(body.getAddress());
        account.setEmail(body.getEmail());
        account.setHeadquarterId(headquarterId);
        account.setPassword(PasswordUtils.hash(body.getPassword()));
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);

        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/public/end-users/parking-stations/{parkingStationId}/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> parkingStationPhoneNumberSignup(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody SignupWithPhoneNumberAndAddressAndNameAndEmailRequest body
    ) throws SafeException {
        String phoneNumber = body.getPhoneNumber();

        if (simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ExistedException(NS.builder().phoneNumbers(phoneNumber));
        }

        EndUserAccount account = new EndUserAccount();
        account.setRns(ResourceNamespaceUtils.generateEndUserAccountNS(account.getId()));
        account.setPhoneNumber(phoneNumber);
        account.setName(body.getName());
        account.setAddress(body.getAddress());
        account.setEmail(body.getEmail());
        account.setParkingStationId(parkingStationId);
        account.setPassword(PasswordUtils.hash(body.getPassword()));
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);

        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @GetMapping("/public/end-users/phone-numbers/{phoneNumber}/is-exists")
    public ResponseEntity<BaseResponse<Boolean>> isPhoneNumberExists(@NotEmpty @NotNull @PathVariable("phoneNumber") String phoneNumber) {
        Boolean isExists = simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(BaseResponse.success(isExists));
    }

    @PostMapping("/public/end-users/forgot-password/phone-numbers/{phoneNumber}")
    // TODO: rate limit
    public ResponseEntity<BaseResponse<String>> forgotPasswordAndResetByPhoneNumber(@NotEmpty @PathVariable("phoneNumber") String phoneNumber) throws SafeException {
        EndUserAccount account = mongoTemplate.findOne(new Query(Criteria.where(KEndUserAccount.phoneNumber).is(phoneNumber)), EndUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().endUsers().phoneNumbers(phoneNumber));
        String otp = authService.generateOTP(4);
        EndUserResetPasswordRequest resetPasswordRequest = new EndUserResetPasswordRequest();
        resetPasswordRequest.setPhoneNumber(phoneNumber);
        resetPasswordRequest.setEndUserAccountId(account.getId());
        resetPasswordRequest.setOtp(otp);
        mongoTemplate.save(resetPasswordRequest);
        smsService.sendSms(phoneNumber, otp);
        return ResponseEntity.ok(BaseResponse.success(resetPasswordRequest.getId()));
    }

    @PostMapping("/public/end-users/reset-password/{resetId}/continue")
    public ResponseEntity<BaseResponse<?>> continueResetPassword(@PathVariable("resetId") String resetId, @Valid @RequestBody ContinueResetPasswordRequest body) throws SafeException {
        EndUserResetPasswordRequest resetPasswordRequest = mongoTemplate.findById(resetId, EndUserResetPasswordRequest.class);
        if (isNull(resetPasswordRequest)) throw new NotFoundException(resetId);
        if (resetPasswordRequest.getIsCompleted()) throw new SafeException("can't not use twice");
        if (!Objects.equals(body.getOtp(), resetPasswordRequest.getOtp())) return ResponseEntity.ok(BaseResponse.failed().message("otp is not correct"));
        String accountId = resetPasswordRequest.getEndUserAccountId();
        EndUserAccount account = mongoTemplate.findById(accountId, EndUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().endUsers(accountId));
        String newHashedPassword = PasswordUtils.hash(body.getNewPassword());
        resetPasswordRequest.setIsCompleted(true);
        resetPasswordRequest.setNewPassword(newHashedPassword);
        mongoTemplate.save(resetPasswordRequest);
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KEndUserAccount.id).is(accountId)
        ), UpdateEndUserAccount.builder().password(newHashedPassword).build(), EndUserAccount.class);
        long matchedCount = updateResult.getMatchedCount();
        if (matchedCount == 0) throw new NotFoundException(NS.builder().endUsers(accountId));
        return ResponseEntity.ok(BaseResponse.success(matchedCount));
    }
}
