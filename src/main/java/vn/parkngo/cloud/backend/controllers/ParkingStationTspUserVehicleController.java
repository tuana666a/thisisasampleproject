package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QTspUserVehicle;
import vn.parkngo.cloud.backend.models.TspUserVehicle;
import vn.parkngo.cloud.backend.models.UTspUserVehicle;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateTspUserVehicleRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateTspUserVehicleRequest;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.Q;

import javax.validation.constraints.NotBlank;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
@Slf4j
public class ParkingStationTspUserVehicleController {
    @Autowired
    private SimpleTspUserVehicleRepository simpleTspUserVehicleRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    private @Autowired RabbitTemplate rabbitTemplate;

    @PostMapping("/{parkingStationId}/tsp/user-vehicles")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateTspUserVehicleRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = Optional.ofNullable(mongoTemplate.findById(Q.id(parkingStationObjectId), ParkingStation.class))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        List<TspUserVehicle> userVehicles = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            TspUserVehicle userVehicle = new TspUserVehicle();

            userVehicle.setId(body.getId() == null ? UUID.randomUUID().toString() : body.getId());
            userVehicle.setParking_station_id(parkingStationObjectId);

            userVehicle.setUser(body.getUser());
            userVehicle.setVehicle(body.getVehicle());
            userVehicle.setTicket(body.getTicket());

            userVehicle.setIs_disable(body.getIs_disable());
            userVehicle.setIo_status(body.getIo_status());
            userVehicle.setIs_lost(body.getIs_lost());

            userVehicles.add(userVehicle);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simpleTspUserVehicleRepository.saveAll(userVehicles);
        userVehicles.forEach(x -> {
            rabbitTemplate.convertAndSend(QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD, x);
            rabbitTemplate.convertAndSend(QueueName.UPDATE_PARKING_CARD_USING_STATUS_FROM_USER_VEHICLE, x);
            rabbitTemplate.convertAndSend(QueueName.MAP_TSP_USER_VEHICLE_TO_END_USER_ACCOUNT, x);
        });
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PutMapping("/{parkingStationId}/tsp/user-vehicles/{uvId}")
    public ResponseEntity<BaseResponse<?>> updateOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @NotBlank @PathVariable("uvId") String uvId,
            @RequestBody UpdateTspUserVehicleRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        TspUserVehicle userVehicle = simpleTspUserVehicleRepository
                .findOne(QTspUserVehicle.tspUserVehicle.parking_station_id.eq(parkingStationObjectId)
                        .and(QTspUserVehicle.tspUserVehicle.id.eq(uvId)))
                .orElseGet(() -> {
                    TspUserVehicle n = new TspUserVehicle();
                    n.setId(uvId);
                    return n;
                });
        userVehicle.getUser().setFullname(body.getFullname());
        userVehicle.getUser().setAvatar(body.getAvatar());
        userVehicle.getUser().setType(body.getType());
        userVehicle.getUser().setDepartment(body.getDepartment());
        userVehicle.getUser().setEmail(body.getEmail());
        userVehicle.getUser().setPhone(body.getPhone());
        userVehicle.getUser().setNearcard(body.getNearcard());
        userVehicle.getUser().setFace_id(body.getFace_id());
        userVehicle.getUser().setProfile(body.getProfile());
        simpleTspUserVehicleRepository.save(userVehicle);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/tsp/user-vehicles/{uvId}")
    public ResponseEntity<BaseResponse<TspUserVehicle>> findById(
            @PathVariable("parkingStationId") String parkingStationId,
            @NotBlank @PathVariable("uvId") String uvId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        TspUserVehicle userVehicle = simpleTspUserVehicleRepository
                .findOne(QTspUserVehicle.tspUserVehicle.parking_station_id.eq(parkingStationObjectId)
                        .and(QTspUserVehicle.tspUserVehicle.id.eq(uvId)))
                .orElseThrow(() -> new NotFoundException(NS.create().tspUserVehicles(uvId)));
        return ResponseEntity.ok(BaseResponse.success(userVehicle));
    }

    @GetMapping("/{parkingStationId}/tsp/user-vehicles")
    public ResponseEntity<BaseResponse<List<TspUserVehicle>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws QueryResolverException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        List<TspUserVehicle> uvs = new QueryExecutor<>(TspUserVehicle.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UTspUserVehicle.parking_station_id)
                        .sorts(sorts)
                        .page(page).size(size)
                        .and(CriteriaBuilder.from(UTspUserVehicle.parking_station_id, "==", parkingStationObjectId)))
                .find();

        return ResponseEntity.ok(BaseResponse.success(uvs));
    }
}
