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
import vn.parkngo.cloud.backend.models.ParkingStationSoftwareAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ParkingStationSoftwareAccountLoginRequest;
import vn.parkngo.cloud.backend.payloads.ParkingStationSoftwareAccountLoginResponse;
import vn.parkngo.cloud.backend.payloads.TspParkingStationSoftwareAccountLoginResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationSoftwareAccountRepository;
import vn.parkngo.cloud.backend.security.Authentication;
import vn.parkngo.cloud.backend.utils.EncodeUtils;

import javax.validation.Valid;
import java.util.Date;

@RestController
@RequestMapping("/api/public/parking-stations")
@Validated
public class PublicParkingStationSoftwareAccountController {
    @Autowired
    private SimpleParkingStationSoftwareAccountRepository simpleParkingStationSoftwareAccountRepository;

    @Autowired
    private Config config;

    @PostMapping("/software-accounts/login")
    public ResponseEntity<BaseResponse<ParkingStationSoftwareAccountLoginResponse>> login(
            @Valid @RequestBody ParkingStationSoftwareAccountLoginRequest body
    ) throws JsonProcessingException, LoginFailedException {
        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = EncodeUtils.sha256().update(password).hex();

        ParkingStationSoftwareAccount account = simpleParkingStationSoftwareAccountRepository.findByUsernameAndPassword(username, hashedPassword)
                .orElseThrow(() -> new LoginFailedException());

        account.setLastLoginAt(System.currentTimeMillis());
        simpleParkingStationSoftwareAccountRepository.save(account);

        Authentication authentication = new Authentication();
        authentication.setNameSpace(NS.create().parkingStations(account.getParkingStationId()).softwareAccounts(account.getId()));
        authentication.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(Authentication.create()
                        .toJson())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        ParkingStationSoftwareAccountLoginResponse result = new ParkingStationSoftwareAccountLoginResponse();
        result.setId(String.valueOf(account.getId()));
        result.setUsername(account.getUsername());
        result.setParkingStationId(String.valueOf(account.getParkingStationId()));
        result.setToken(token);

        return ResponseEntity.ok(BaseResponse.success(result));
    }

    @PostMapping("/software-accounts/tsp/login")
    public ResponseEntity<BaseResponse<TspParkingStationSoftwareAccountLoginResponse>> tspLogin(
            @Valid @RequestBody ParkingStationSoftwareAccountLoginRequest body
    ) throws JsonProcessingException, LoginFailedException {
        String username = body.getUsername();
        String password = body.getPassword();
        String hashedPassword = EncodeUtils.sha256().update(password).hex();

        ParkingStationSoftwareAccount account = simpleParkingStationSoftwareAccountRepository.findByUsernameAndPassword(username, hashedPassword)
                .orElseThrow(() -> new LoginFailedException());

        account.setLastLoginAt(System.currentTimeMillis());
        simpleParkingStationSoftwareAccountRepository.save(account);

        Authentication authentication = new Authentication();
        authentication.setNameSpace(NS.create().parkingStations(account.getParkingStationId()).softwareAccounts(account.getId()));
        authentication.setAccountId(account.getId());
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(authentication.toJson())
                .withExpiresAt(new Date((new Date()).getTime() + config.JWT_DURATION_MS))
                .sign(Algorithm.HMAC512(config.JWT_SECRET));

        TspParkingStationSoftwareAccountLoginResponse result = new TspParkingStationSoftwareAccountLoginResponse();
        result.setId(String.valueOf(account.getId()));
        result.setUsername(account.getUsername());
        result.setParking_station_id(String.valueOf(account.getParkingStationId()));
        result.setToken(token);

        return ResponseEntity.ok(BaseResponse.success(result));
    }
}
