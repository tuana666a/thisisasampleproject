package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.EndUserAlreadyRegisterParkingStationException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserRegisterParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.EndUserRegisterParkingStationMessage;
import vn.parkngo.cloud.backend.payloads.EndUserRegisterParkingStationRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserRegisterParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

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
    private RabbitTemplate rabbitTemplate;

    @PostMapping("/current/registered-parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> registerMany(
            @Valid @RequestBody ManyRequest<EndUserRegisterParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

        List<EndUserRegisterParkingStation> registrations = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String parkingStationId = body.getParkingStationId();
                ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
                if (simpleEndUserRegisterParkingStationRepository.existsByEndUserAccountIdAndParkingStationId(accountObjectId, parkingStationObjectId)) {
                    throw new EndUserAlreadyRegisterParkingStationException(accountId, parkingStationId);
                }
                EndUserRegisterParkingStation register = new EndUserRegisterParkingStation();
                register.setEndUserAccountId(accountObjectId);
                register.setParkingStationId(parkingStationObjectId);
                registrations.add(register);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleEndUserRegisterParkingStationRepository.saveAll(registrations);

        for (EndUserRegisterParkingStation registration : registrations) {
            EndUserRegisterParkingStationMessage message = new EndUserRegisterParkingStationMessage();
            ObjectId parkingStationId = registration.getParkingStationId();
            ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                    .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
            message.setEndUserAccountId(endUserAccount.getId());
            message.setParkingStationId(parkingStation.getId());
            if (parkingStation.getIsTspBackSyncEnabled()) {
                rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION, message);
            }
        }
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/current/registered-parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> getRegistered() throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        List<ParkingStation> parkingStations = simpleEndUserRegisterParkingStationRepository.findByEndUserAccountId(accountObjectId)
                .stream()
                .map(x -> x.getParkingStationId())
                .map(x -> simpleParkingStationRepository.findById(x).orElse(null))
                .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @DeleteMapping("/current/registered-parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<?>> deleteRegistered(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        simpleEndUserRegisterParkingStationRepository.deleteByEndUserAccountIdAndParkingStationId(accountObjectId, parkingStationObjectId);
        return ResponseEntity.ok(BaseResponse.success());
    }
}
