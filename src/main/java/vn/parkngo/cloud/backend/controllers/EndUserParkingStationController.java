package vn.parkngo.cloud.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.authorizations.EndUserRules;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.EndUserAlreadyRegisterParkingStationException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserRegisterParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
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
    private @Autowired MongoTemplate mongoTemplate;

    @PostMapping("/end-users/current/registered-parking-stations")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> registerMany(
            @Valid @RequestBody ManyRequest<EndUserRegisterParkingStationRequest> bodies
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));

        List<EndUserRegisterParkingStation> registrations = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                String parkingStationId = body.getParkingStationId();
                if (simpleEndUserRegisterParkingStationRepository.existsByEndUserAccountIdAndParkingStationId(accountId, parkingStationId)) {
                    throw new EndUserAlreadyRegisterParkingStationException(accountId, parkingStationId);
                }
                EndUserRegisterParkingStation register = new EndUserRegisterParkingStation();
                register.setEndUserAccountId(accountId);
                register.setParkingStationId(parkingStationId);
                registrations.add(register);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleEndUserRegisterParkingStationRepository.saveAll(registrations);

        for (EndUserRegisterParkingStation registration : registrations) {
            EndUserRegisterParkingStationMessage message = new EndUserRegisterParkingStationMessage();
            String parkingStationId = registration.getParkingStationId();
            ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId).orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
            message.setEndUserAccountId(endUserAccount.getId());
            message.setParkingStationId(parkingStation.getId());
            if (parkingStation.getIsTspBackSyncEnabled()) {
                rabbitTemplate.convertAndSend(QueueName.CREATE_TSP_USER_VEHICLE_CREATED_OP_LOG_WHEN_END_USER_REGISTER_PARKING_STATION, message);
            }
        }
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/end-users/current/registered-parking-stations")
    public ResponseEntity<BaseResponse<List<ParkingStation>>> getRegistered() throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        List<ParkingStation> parkingStations = simpleEndUserRegisterParkingStationRepository.findByEndUserAccountId(accountId)
                .stream()
                .map(x -> x.getParkingStationId())
                .map(x -> simpleParkingStationRepository.findById(x).orElse(null))
                .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponse.success(parkingStations));
    }

    @DeleteMapping("/end-users/current/registered-parking-stations/{parkingStationId}")
    public ResponseEntity<BaseResponse<?>> deleteRegistered(
            @PathVariable("parkingStationId") String parkingStationId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        simpleEndUserRegisterParkingStationRepository.deleteByEndUserAccountIdAndParkingStationId(accountId, parkingStationId);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PostMapping("/end-users/current/parking-stations/{parkingStationId}/parking-cards")
    // TODO: rate limit
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingCardApplicationRequest> bodies
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountId).orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId).orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));

        EndUserRules.requireLevel1(endUserAccount);

        List<ParkingCard> cards = new LinkedList<>();
        bodies.getData().forEach(body -> {
            ParkingCard parkingCard = new ParkingCard();

            parkingCard.setHeadquarterId(parkingStation.getHeadquarterId());
            parkingCard.setParkingStationId(parkingStationId);

            parkingCard.setType(body.getParkingCardType());

            parkingCard.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
            parkingCard.setParkingVehicleType(body.getParkingVehicleType());

            parkingCard.setCreatedAt(System.currentTimeMillis());
            parkingCard.setUpdatedAt(System.currentTimeMillis());

            parkingCard.setCustomerPhoneNumber(endUserAccount.getPhoneNumber());
            parkingCard.setCustomerName(endUserAccount.getName());
            parkingCard.setCustomerFullName(endUserAccount.getFullName());
            parkingCard.setCustomerUsername(endUserAccount.getUsername());
            parkingCard.setCustomerAddress(endUserAccount.getAddress());
            parkingCard.setCustomerEmail(endUserAccount.getEmail());

            LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

            parkingCard.setStartedAt(body.getStartedAt());
            parkingCard.setRegisteredMonths(body.getRegisteredMonths());
            parkingCard.setExpiredAt(expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

            parkingCard.setActivateStatus(ParkingCardActivateStatus.WAIT_FOR_ACTIVATE);

            cards.add(parkingCard);
        });

        mongoTemplate.insertAll(cards);

        List<EndUserHasParkingCard> havings = cards.stream().map(x -> {
            String parkingCardId = x.getId();
            String endUserId = endUserAccount.getId();
            EndUserHasParkingCard has = new EndUserHasParkingCard();
            has.setParkingCardId(parkingCardId);
            has.setEndUserAccountId(endUserId);
            has.setDescribe("direct");
            return has;
        }).collect(Collectors.toList());

        mongoTemplate.insertAll(havings);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @PostMapping("/end-users/current/parking-stations/{parkingStationId}/parking-card")
    // TODO: rate limit
    public ResponseEntity<BaseResponse<ParkingCard>> create(
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingCardApplicationRequest body
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException(NS.builder().endUsers(accountId)));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        EndUserRules.requireLevel1(endUserAccount);
        // create new parking card
        ParkingCard parkingCard = new ParkingCard();

        parkingCard.setHeadquarterId(parkingStation.getHeadquarterId());
        parkingCard.setParkingStationId(parkingStationId);

        parkingCard.setType(body.getParkingCardType());

        parkingCard.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
        parkingCard.setParkingVehicleType(body.getParkingVehicleType());

        parkingCard.setCreatedAt(System.currentTimeMillis());
        parkingCard.setUpdatedAt(System.currentTimeMillis());

        parkingCard.setCustomerPhoneNumber(endUserAccount.getPhoneNumber());
        parkingCard.setCustomerName(endUserAccount.getName());
        parkingCard.setCustomerFullName(endUserAccount.getFullName());
        parkingCard.setCustomerUsername(endUserAccount.getUsername());
        parkingCard.setCustomerAddress(endUserAccount.getAddress());
        parkingCard.setCustomerEmail(endUserAccount.getEmail());

        LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

        parkingCard.setStartedAt(body.getStartedAt());
        parkingCard.setRegisteredMonths(body.getRegisteredMonths());
        parkingCard.setExpiredAt(expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

        parkingCard.setActivateStatus(ParkingCardActivateStatus.WAIT_FOR_ACTIVATE);

        mongoTemplate.save(parkingCard);

        // create end user has parking card
        String parkingCardId = parkingCard.getId();
        String endUserId = endUserAccount.getId();

        EndUserHasParkingCard has = new EndUserHasParkingCard();
        has.setParkingCardId(parkingCardId);
        has.setEndUserAccountId(endUserId);
        has.setDescribe("direct");

        mongoTemplate.save(has);
        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }
}
