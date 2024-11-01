package vn.parkngo.cloud.backend.controllers;

import static java.util.Objects.isNull;

import java.util.LinkedHashMap;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.result.UpdateResult;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KTspUserVehicle;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspUserVehicle;
import vn.parkngo.cloud.backend.models.UpdateTspUserVehicle;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.MapTspUserVehicleMessage;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.ParkingStationService;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationTspUserVehicleController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired ParkingStationService parkingStationService;
    private @Autowired AuthService authService;

    @PostMapping("/parking-stations/{parkingStationId}/tsp-user-vehicles/{uvId}")
    public ResponseEntity<BaseResponse<Long>> upsertById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("uvId") String uvId,
            @RequestBody LinkedHashMap<String, ?> raw) throws SafeException {
        authService.hasActionName("Post", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        // to avoid duplicate correct parking station message
        var collectionName = parkingStationService.getThenCorrectTspUserVehicleCollectionName(parkingStation);
        UpdateResult updateResult = mongoTemplate.upsert(new Query(Criteria.where(KTspUserVehicle.id).is(uvId)),
                UpdateTspUserVehicle.builder().raw(raw).build(),
                TspUserVehicle.class,
                collectionName);
        TspUserVehicle tspUserVehicle = mongoTemplate.findById(uvId, TspUserVehicle.class, collectionName);
        var message = new MapTspUserVehicleMessage();
        message.setParkingStationId(parkingStationId);
        message.setParkingStation(parkingStation);
        message.setTspUserVehicle(tspUserVehicle);
        rabbitTemplate.convertAndSend(QueueName.mapTspUserVehicleToParkingCard, message);
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/parking-stations/{parkingStationId}/tsp-user-vehicles/{uvId}")
    public ResponseEntity<BaseResponse<TspUserVehicle>> getById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("uvId") String uvId) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        TspUserVehicle tspUserVehicle = mongoTemplate.findById(uvId,
                TspUserVehicle.class,
                parkingStationService.getThenCorrectTspUserVehicleCollectionName(parkingStation));
        if (isNull(tspUserVehicle))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingHistories(uvId));
        return ResponseEntity.ok(BaseResponse.success(tspUserVehicle));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/tsp-user-vehicles/{uvId}")
    public ResponseEntity<BaseResponse<Long>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("uvId") String uvId) throws SafeException {
        authService.hasActionName("Delete", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        var deleteResult = mongoTemplate.remove(
                new Query(Criteria.where(KTspUserVehicle.id).is(uvId)),
                TspUserVehicle.class,
                parkingStationService.getThenCorrectTspUserVehicleCollectionName(parkingStation));
        // TODO: delete parking card when uv deleted
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }
}
