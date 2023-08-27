package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.authorizations.EndUserRules;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.EndUserHasParkingCard;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingCardApplicationRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserParkingStationParkingCardController {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostMapping("/current/parking-stations/{parkingStationId}/parking-cards")
    // TODO: rate limit
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateParkingCardApplicationRequest> bodies
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));

        EndUserRules.requireLevel1(endUserAccount);

        List<ParkingCard> toBeInserted = new LinkedList<>();
        bodies.getData().forEach(body -> {
            ParkingCard parkingCard = new ParkingCard();

            parkingCard.setHeadquarterId(parkingStation.getHeadquarterId());
            parkingCard.setParkingStationId(parkingStationObjectId);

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

            toBeInserted.add(parkingCard);
        });

        List<ParkingCard> savedCards = simpleParkingCardRepository.saveAll(toBeInserted);

        List<EndUserHasParkingCard> havings = savedCards.stream().map(x -> {
            ObjectId parkingCardId = x.getId();
            ObjectId endUserId = endUserAccount.getId();
            EndUserHasParkingCard has = new EndUserHasParkingCard();
            has.setParkingCardId(parkingCardId);
            has.setEndUserAccountId(endUserId);
            has.setDescribe("direct");
            return has;
        }).collect(Collectors.toList());

        simpleEndUserHasParkingCardRepository.saveAll(havings);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @PostMapping("/current/parking-stations/{parkingStationId}/parking-card")
    // TODO: rate limit
    public ResponseEntity<BaseResponse<ParkingCard>> create(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody CreateParkingCardApplicationRequest body
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();

        ObjectId accountObjectId = ObjectIdUtils.requireObjectId(accountId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        EndUserRules.requireLevel1(endUserAccount);
        // create new parking card
        ParkingCard parkingCard = new ParkingCard();

        parkingCard.setHeadquarterId(parkingStation.getHeadquarterId());
        parkingCard.setParkingStationId(parkingStationObjectId);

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

        ParkingCard savedParkingCard = simpleParkingCardRepository.save(parkingCard);

        // create end user has parking card
        ObjectId parkingCardId = savedParkingCard.getId();
        ObjectId endUserId = endUserAccount.getId();

        EndUserHasParkingCard has = new EndUserHasParkingCard();
        has.setParkingCardId(parkingCardId);
        has.setEndUserAccountId(endUserId);
        has.setDescribe("direct");

        simpleEndUserHasParkingCardRepository.save(has);
        return ResponseEntity.ok(BaseResponse.success(savedParkingCard));
    }
}
