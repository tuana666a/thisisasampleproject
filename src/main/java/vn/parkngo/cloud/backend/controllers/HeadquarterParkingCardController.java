package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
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
import vn.parkngo.cloud.backend.models.KParkingCard;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.UpdateParkingCard;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import javax.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingCardController {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/headquarters/{headquarterId}/parking-cards")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateParkingCardRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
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

    @GetMapping("/headquarters/{headquarterId}/parking-cards")
    public ResponseEntity<BaseResponse<List<ParkingCard>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<ParkingCard> parkingCards = new QueryExecutor<>(mongoTemplate, ParkingCard.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingStation.headquarterId)
                .addCriteriaPart(KParkingStation.headquarterId, Operator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingCards));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody UpdateParkingCardRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        Update update = UpdateParkingCard.builder()
                .type(body.getType())
                .customerEmailIfNotNull(body.getCustomerEmail())
                .customerNameIfNotNull(body.getCustomerName())
                .customerFullNameIfNotNull(body.getCustomerFullName())
                .customerAddressIfNotNull(body.getCustomerAddress())
                .customerPhoneNumberIfNotNull(body.getCustomerPhoneNumber())
                .parkingVehicleTypeIfNotNull(body.getParkingVehicleType())
                .parkingVehiclePlateNumberIfNotNull(body.getParkingVehiclePlateNumber())
                .parkingVehicleBrandIfNotNull(body.getParkingVehicleBrand())
                .parkingVehicleColorIfNotNull(body.getParkingVehicleColor())
                .descriptionIfNotNull(body.getDescription())
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingCard.id).is(parkingCardId).and(KParkingCard.headquarterId).is(headquarterId)
        ), update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingCards(parkingCardId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-cards/{parkingCardId}/activate")
    public ResponseEntity<BaseResponse<Long>> activate(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingCardId") String parkingCardId,
            @Valid @RequestBody ActivateParkingCardRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));

        LocalDate startedAt = Instant.ofEpochMilli(body.getStartedAt()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expiredAt = startedAt.plusMonths(body.getRegisteredMonths());

        Update update = UpdateParkingCard.builder()
                .startedAt(body.getStartedAt())
                .registeredMonths(body.getRegisteredMonths())
                .expiredAt(expiredAt.atTime(0, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                .activateStatus(ParkingCardActivateStatus.ACTIVATED)
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KParkingCard.id).is(parkingCardId).and(KParkingCard.headquarterId).is(headquarterId)
        ), update, ParkingCard.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingCards(parkingCardId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-cards/{parkingCardId}")
    public ResponseEntity<BaseResponse<ParkingCard>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingCardId") String parkingCardId
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        ParkingCard parkingCard = simpleParkingCardRepository.findByIdAndHeadquarterId(parkingCardId, headquarterId)
                .orElseThrow(() -> new NotFoundException(NS.builder().headquarters(headquarterId).parkingCards(parkingCardId)));
        simpleParkingCardRepository.deleteById(parkingCard.getId());
        return ResponseEntity.ok(BaseResponse.success(parkingCard));
    }
}
