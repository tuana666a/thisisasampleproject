package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.exceptions.ExistedException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.UpdateParkingCard;
import vn.parkngo.cloud.backend.models.UpdateParkingStation;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.C;

import javax.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterParkingCardController {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/{headquarterId}/parking-cards")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateParkingCardRequest> bodies
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.builder().headquarters(headquarterId));
        List<ParkingCard> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!headquarterService.existsById(headquarterId)) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId));
                }

                if (simpleParkingCardRepository.existsByCode(body.getCode())) {
                    throw new ExistedException(NS.builder().parkingCards().codes(body.getCode()));
                }

                ParkingCard parkingCard = new ParkingCard();

                parkingCard.setHeadquarterId(headquarterId);
                parkingCard.setParkingStationId(null);

                parkingCard.setType(body.getType());
                parkingCard.setCode(body.getCode());

                parkingCard.setCustomerPhoneNumber(body.getCustomerPhoneNumber());
                parkingCard.setCustomerUsername(body.getCustomerUsername());
                parkingCard.setCustomerFullName(body.getCustomerFullName());
                parkingCard.setCustomerAddress(body.getCustomerAddress());
                parkingCard.setCustomerName(body.getCustomerName());
                parkingCard.setCustomerEmail(body.getCustomerEmail());

                parkingCard.setParkingVehicleType(body.getParkingVehicleType());
                parkingCard.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
                parkingCard.setParkingVehicleBrand(body.getParkingVehicleBrand());
                parkingCard.setParkingVehicleColor(body.getParkingVehicleColor());

                parkingCard.setCreatedAt(System.currentTimeMillis());
                parkingCard.setUpdatedAt(System.currentTimeMillis());
                parkingCard.setDescription(body.getDescription());

                parkingCard.setActivateStatus(ParkingCardActivateStatus.WAIT_FOR_ACTIVATE);

                toBeInserted.add(parkingCard);
                return BaseResponse.success(parkingCard);
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleParkingCardRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{headquarterId}/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingCard> parkingCards = new QueryExecutor<>(mongoTemplate, ParkingCard.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(UpdateParkingStation.headquarterId)
                .addCriteriaPart(UpdateParkingStation.headquarterId, Config.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @PutMapping("/{headquarterId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateParkingCardRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.builder().headquarters(headquarterId));

        Update update = new Update();
        UpdateParkingCard.type(update, body.getType());

        UpdateParkingCard.customerEmailIfNotNull(update, body.getCustomerEmail());
        UpdateParkingCard.customerNameIfNotNull(update, body.getCustomerName());
        UpdateParkingCard.customerFullNameIfNotNull(update, body.getCustomerFullName());
        UpdateParkingCard.customerAddressIfNotNull(update, body.getCustomerAddress());
        UpdateParkingCard.customerPhoneNumberIfNotNull(update, body.getCustomerPhoneNumber());

        UpdateParkingCard.parkingVehicleTypeIfNotNull(update, body.getParkingVehicleType());
        UpdateParkingCard.parkingVehiclePlateNumberIfNotNull(update, body.getParkingVehiclePlateNumber());
        UpdateParkingCard.parkingVehicleBrandIfNotNull(update, body.getParkingVehicleBrand());
        UpdateParkingCard.parkingVehicleColorIfNotNull(update, body.getParkingVehicleColor());

        UpdateParkingCard.descriptionIfNotNull(update, body.getDescription());
        UpdateParkingCard.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(parkingCardId).and(UpdateParkingCard.headquarterId).is(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingCards(parkingCardId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/parking-cards/{parkingCardId}/activate")
    public ResponseEntity<BaseResponse<Long>> activate(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ActivateParkingCardRequest body
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Put", NS.builder().headquarters(headquarterId));

        LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

        Update update = new Update();
        UpdateParkingCard.startedAt(update, body.getStartedAt());
        UpdateParkingCard.registeredMonths(update, body.getRegisteredMonths());
        UpdateParkingCard.expiredAt(update, expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        UpdateParkingCard.activateStatus(update, ParkingCardActivateStatus.ACTIVATED);
        UpdateParkingCard.updatedAt(update, System.currentTimeMillis());

        Query q = new Query(C.id(parkingCardId).and(UpdateParkingCard.headquarterId).is(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingCards(parkingCardId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{headquarterId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Delete", NS.builder().headquarters(headquarterId));
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndHeadquarterId(parkingCardId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingCards(parkingCardId)));
        simpleParkingCardRepository.deleteById(parkingCard.getId());
        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }
}
