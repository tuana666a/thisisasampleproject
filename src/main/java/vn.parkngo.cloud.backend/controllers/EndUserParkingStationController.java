package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.EndUserAlreadyRegisterParkingStationException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserRegisterParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserRegisterParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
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
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserParkingStationController {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserRegisterParkingStationRepository simpleEndUserRegisterParkingStationRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private AutoMapper autoMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostMapping("/current/registered-parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> registerMany(
            @Valid @RequestBody ManyRequest<EndUserRegisterParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

        List<EndUserRegisterParkingStation> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String parkingStationId = body.getParkingStationId();
                ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
                if (simpleEndUserRegisterParkingStationRepository.existsByEndUserAccountIdAndParkingStationId(accountObjectId, parkingStationObjectId)) {
                    throw new EndUserAlreadyRegisterParkingStationException(accountId, parkingStationId);
                }
                EndUserRegisterParkingStation register = new EndUserRegisterParkingStation();
                register.setEndUserAccountId(accountObjectId);
                register.setParkingStationId(parkingStationObjectId);
                toBeInserted.add(register);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleEndUserRegisterParkingStationRepository.saveAll(toBeInserted);

        for (EndUserRegisterParkingStation r : toBeInserted) {
            EndUserRegisterParkingStationMessage message = new EndUserRegisterParkingStationMessage();
            try {
                ParkingStation parkingStation = new ParkingStation();
                parkingStation.setId(r.getParkingStationId());
                message.setEndUserAccountMessage(autoMapper.convert(endUserAccount, EndUserAccountMessage.class));
                message.setParkingStationMessage(autoMapper.convert(parkingStation, ParkingStationMessage.class));
                rabbitTemplate.convertAndSend(NS.END_USERS_REGISTER_PARKING_STATIONS, RoutingKey.CREATED, message);
            } catch (AutoMapperException ignored) {
            }
        }
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/current/registered-parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> getRegistered() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);

        List<ParkingStation> parkingStations = simpleEndUserRegisterParkingStationRepository.findByEndUserAccountId(accountObjectId)
                .stream()
                .map(x -> x.getParkingStationId())
                .map(x -> simpleParkingStationRepository.findById(x).orElse(null))
                .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @DeleteMapping("/current/registered-parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<?>> deleteRegistered(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        simpleEndUserRegisterParkingStationRepository.deleteByEndUserAccountIdAndParkingStationId(accountObjectId, parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success());
    }
}
