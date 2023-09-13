package vn.parkngo.cloud.backend.controllers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.configs.Config;
import vn.parkngo.cloud.backend.constants.EndUserLevel;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.ExistedException;
import vn.parkngo.cloud.backend.exceptions.LoginFailedException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.exceptions.UsernameTakenException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserAccountPreference;
import vn.parkngo.cloud.backend.models.QEndUserAccount;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountPreferenceRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.utils.EncodeUtils;
import vn.parkngo.cloud.backend.utils.EndUserPreferenceUtils;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotInBlackListUsername;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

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
    private Config config;

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> login(
            @Valid @RequestBody UserNameAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException, IllegalArgumentException, JWTCreationException {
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

        Authentication authentication = new Authentication();
        authentication.setNameSpace(NS.create().endUsers(account.getId()));
        authentication.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(authentication.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        EndUserLoginResponse response = new EndUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        response.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/phone-number/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> phoneNumberLogin(
            @Valid @RequestBody PhoneNumberAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException {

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

        Authentication authentication = new Authentication();
        authentication.setNameSpace(NS.create().endUsers(account.getId()));
        authentication.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(authentication.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        EndUserLoginResponse response = new EndUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        response.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/email/login")
    public ResponseEntity<BaseResponse<EndUserLoginResponse>> emailLogin(
            @Valid @RequestBody EmailAndPasswordLoginRequest body
    ) throws SafeException, JsonProcessingException {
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

        Authentication authentication = new Authentication();
        authentication.setNameSpace(NS.create().endUsers(account.getId()));
        authentication.setAccountId(account.getId());

        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(authentication.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        EndUserLoginResponse response = new EndUserLoginResponse();
        BeanUtils.copyProperties(account, response);
        response.setToken(token);
        response.setLanguage(preference.getLanguage());

        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PostMapping("/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> signup(
            @Valid @RequestBody @NotInBlackListUsername SignupWithUserNameAndPasswordRequest body
    ) throws UsernameTakenException {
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
        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> phoneNumberSignup(@Valid @RequestBody SignupWithPhoneNumberRequest body) throws Exception {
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
        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/email/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> emailSignup(
            @Valid @RequestBody SignupWithEmailRequest body
    ) throws SafeException {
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

        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/headquarters/{headquarterId}/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> headquarterPhoneNumberSignup(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody SignupWithPhoneNumberAndAddressAndNameAndEmailRequest body
    ) throws SafeException {
        String phoneNumber = body.getPhoneNumber();
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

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

        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @PostMapping("/parking-stations/{parkingStationId}/phone-number/signup")
    public ResponseEntity<BaseResponse<EndUserAccount>> parkingStationPhoneNumberSignup(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody SignupWithPhoneNumberAndAddressAndNameAndEmailRequest body
    ) throws SafeException {
        String phoneNumber = body.getPhoneNumber();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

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

        return ResponseEntity.ok(BaseResponse.success(savedAccount));
    }

    @GetMapping("/phone-numbers/{phoneNumber}/is-exists")
    public ResponseEntity<BaseResponse<Boolean>> isPhoneNumberExists(@NotEmpty @NotNull @PathVariable("phoneNumber") String phoneNumber) {
        Boolean isExists = simpleEndUserAccountRepository.existsByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(BaseResponse.success(isExists));
    }
}
