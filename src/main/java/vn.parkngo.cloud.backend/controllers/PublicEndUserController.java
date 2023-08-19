package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.core.JsonProcessingException;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.EndUserPreferenceUtils;
import vn.parkngo.cloud.backend.constants.EndUserLevel;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.ExistedException;
import vn.parkngo.cloud.backend.exceptions.LoginFailedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.exceptions.UsernameTakenException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserAccountPreference;
import vn.parkngo.cloud.backend.models.QEndUserAccount;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountPreferenceRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotInBlackListUsername;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

@RestController()
@RequestMapping("/api/public/end-users")
@Validated
public class PublicEndUserController {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserAccountPreferenceRepository simpleEndUserAccountPreferenceRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AutoMapper autoMapper;

    @Autowired
    private Config config;

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> login(
            @Valid @RequestBody UserNameAndPasswordLoginRequest body
    ) throws SafeException, AutoMapperException {
        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = EncodeUtils.sha256().update(password).hex();

        QEndUserAccount q = QEndUserAccount.endUserAccount;
        EndUserAccount account = simpleEndUserAccountRepository
                .findOne(q.username.eq(username)
                        .and(q.password.eq(hashedPassword))
                        .and(q.isDeleted.isFalse()))
                .orElseThrow(() -> new LoginFailedException());

        EndUserAccountPreference preference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(account.getId()).orElse(EndUserPreferenceUtils.createWithAccountId(account.getId()));

        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(Authentication.create()
                        .nameSpace(NS.create().endUsers(account.getId()).build())
                        .accountId(account.getId().toString())
                        .toToken())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        EndUserLoginResponse result = autoMapper.convert(account, EndUserLoginResponse.class);
        result.setToken(token);
        result.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(result));
    }

    @PostMapping("/phone-number/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> phoneNumberLogin(
            @Valid @RequestBody PhoneNumberAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException, AutoMapperException {

        String phoneNumber = body.getPhoneNumber();
        String password = body.getPassword();
        String hashedPassword = EncodeUtils.sha256().update(password).hex();

        QEndUserAccount q = QEndUserAccount.endUserAccount;
        EndUserAccount account = simpleEndUserAccountRepository
                .findOne(q.phoneNumber.eq(phoneNumber)
                        .and(q.password.eq(hashedPassword))
                        .and(q.isDeleted.isFalse()))
                .orElseThrow(() -> new LoginFailedException());

        EndUserAccountPreference preference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(account.getId()).orElse(EndUserPreferenceUtils.createWithAccountId(account.getId()));

        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(Authentication.create()
                        .nameSpace(NS.create().endUsers(account.getId()).build())
                        .accountId(account.getId().toString())
                        .toToken())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        EndUserLoginResponse result = autoMapper.convert(account, EndUserLoginResponse.class);
        result.setToken(token);
        result.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(result));
    }

    @PostMapping("/email/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> emailLogin(
            @Valid @RequestBody EmailAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException, AutoMapperException {
        String email = body.getEmail();
        String password = body.getPassword();
        String hashedPassword = EncodeUtils.sha256().update(password).hex();

        QEndUserAccount q = QEndUserAccount.endUserAccount;
        EndUserAccount account = simpleEndUserAccountRepository
                .findOne(q.email.eq(email)
                        .and(q.password.eq(hashedPassword))
                        .and(q.isDeleted.isFalse()))
                .orElseThrow(() -> new LoginFailedException());

        EndUserAccountPreference preference = simpleEndUserAccountPreferenceRepository.findByEndUserAccountId(account.getId())
                .orElse(EndUserPreferenceUtils.createWithAccountId(account.getId()));

        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(Authentication.create()
                        .nameSpace(NS.create().endUsers(account.getId()).build())
                        .accountId(account.getId().toString())
                        .toToken())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        EndUserLoginResponse result = autoMapper.convert(account, EndUserLoginResponse.class);
        result.setToken(token);
        result.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(result));
    }

    @PostMapping("/signup")
    public ResponseEntity<BaseResponse<EndUserAccountResponse>> signup(
            @Valid @RequestBody @NotInBlackListUsername SignupWithUserNameAndPasswordRequest body
    ) throws UsernameTakenException, AutoMapperException {
        String username = body.getUsername();

        if (simpleEndUserAccountRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        EndUserAccount account = new EndUserAccount();
        account.setUsername(username);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setCreatedAt(System.currentTimeMillis());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);
        rabbitTemplate.convertAndSend(NS.END_USERS, RoutingKey.CREATED, savedAccount.getId().toString());
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(savedAccount, EndUserAccountResponse.class)));
    }

    @PostMapping("/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccountResponse>> phoneNumberSignup(@Valid @RequestBody SignupWithPhoneNumberRequest body) throws Exception {
        String phoneNumber = body.getPhoneNumber();

        if (simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ExistedException(NS.create().phoneNumbers(phoneNumber));
        }

        EndUserAccount account = new EndUserAccount();
        account.setPhoneNumber(phoneNumber);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setCreatedAt(System.currentTimeMillis());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);
        rabbitTemplate.convertAndSend(NS.END_USERS, RoutingKey.CREATED, savedAccount.getId().toString());
        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(savedAccount, EndUserAccountResponse.class)));
    }

    @PostMapping("/email/signup")
    public ResponseEntity<BaseResponse<EndUserAccountResponse>> emailSignup(
            @Valid @RequestBody SignupWithEmailRequest body
    ) throws SafeException, AutoMapperException {
        String email = body.getEmail();

        if (simpleEndUserAccountRepository.existsByEmail(email)) {
            throw new ExistedException(NS.create().emails(email));
        }

        EndUserAccount account = new EndUserAccount();
        account.setEmail(email);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setCreatedAt(System.currentTimeMillis());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);
        rabbitTemplate.convertAndSend(NS.END_USERS, RoutingKey.CREATED, savedAccount.getId().toString());

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(savedAccount, EndUserAccountResponse.class)));
    }

    @PostMapping("/headquarters/{headquarterId}/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccountResponse>> headquarterPhoneNumberSignup(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody SignupWithPhoneNumberAndAddressAndNameAndEmailRequest body
    ) throws SafeException, AutoMapperException {
        String phoneNumber = body.getPhoneNumber();
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);

        if (simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ExistedException(NS.create().phoneNumbers(phoneNumber));
        }

        EndUserAccount account = new EndUserAccount();
        account.setPhoneNumber(phoneNumber);
        account.setName(body.getName());
        account.setAddress(body.getAddress());
        account.setEmail(body.getEmail());
        account.setHeadquarterId(headquarterObjectId);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);
        rabbitTemplate.convertAndSend(NS.END_USERS, RoutingKey.CREATED, savedAccount.getId().toString());

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(savedAccount, EndUserAccountResponse.class)));
    }

    @PostMapping("/parking-stations/{parkingStationId}/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccountResponse>> parkingStationPhoneNumberSignup(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody SignupWithPhoneNumberAndAddressAndNameAndEmailRequest body
    ) throws SafeException, AutoMapperException {
        String phoneNumber = body.getPhoneNumber();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        if (simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ExistedException(NS.create().phoneNumbers(phoneNumber));
        }

        EndUserAccount account = new EndUserAccount();
        account.setPhoneNumber(phoneNumber);
        account.setName(body.getName());
        account.setAddress(body.getAddress());
        account.setEmail(body.getEmail());
        account.setParkingStationId(parkingStationObjectId);
        account.setPassword(EncodeUtils.sha256().update(body.getPassword()).hex());
        account.setLevel(EndUserLevel.WAIT_FOR_ACTIVATE);

        EndUserAccount savedAccount = simpleEndUserAccountRepository.save(account);
        rabbitTemplate.convertAndSend(NS.END_USERS, RoutingKey.CREATED, savedAccount.getId().toString());

        return ResponseEntity.ok(BaseResponse.success(autoMapper.convert(savedAccount, EndUserAccountResponse.class)));
    }

    @GetMapping("/phone-numbers/{phoneNumber}/is-exists")
    public ResponseEntity<BaseResponse<Boolean>> isPhoneNumberExists(@NotEmpty @NotNull @PathVariable("phoneNumber") String phoneNumber) {
        Boolean isExists = simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(BaseResponse.success(isExists));
    }
}
