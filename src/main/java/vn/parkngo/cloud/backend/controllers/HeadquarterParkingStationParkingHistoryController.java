package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.tuana9a.spring.mongo.qrisolver.configs.SupportedOperator;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KParkingHistory;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingHistoryRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.LinkedList;
import java.util.List;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationParkingHistoryController {
    private @Autowired MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;
    private @Autowired AuthService authService;

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-histories")
    public ResponseEntity<BaseResponse<?>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateParkingHistoryRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        List<ParkingHistory> parkingHistories = new LinkedList<>();

        for (CreateParkingHistoryRequest body : bodies.getData()) {
            ParkingHistory parkingHistory = new ParkingHistory();

            parkingHistory.setParkingStationId(parkingStationId);
            parkingHistory.setHeadquarterId(parkingStation.getHeadquarterId());
            parkingHistory.setParkingStationName(parkingStation.getName());
            parkingHistory.setParkingStationAddress(parkingStation.getAddress());
            parkingHistory.setParkingStationMapUrl(parkingStation.getMapUrl());
            parkingHistory.setParkingStationLatitude(parkingStation.getLatitude());
            parkingHistory.setParkingStationLongitude(parkingStation.getLongitude());

            parkingHistory.setType(body.getType());

            parkingHistory.setParkingCardId(body.getParkingCardId());
            parkingHistory.setParkingCardType(body.getParkingCardType());

            parkingHistory.setCustomerName(body.getCustomerName());
            parkingHistory.setCustomerFullName(body.getCustomerFullName());
            parkingHistory.setCustomerPhoneNumber(body.getCustomerPhoneNumber());
            parkingHistory.setCustomerAddress(body.getCustomerAddress());
            parkingHistory.setCustomerEmail(body.getCustomerEmail());
            parkingHistory.setCustomerUsername(body.getCustomerUsername());

            parkingHistory.setMoney(body.getMoney());
            parkingHistory.setParkingVehicleType(body.getParkingVehicleType());
            parkingHistory.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());

            parkingHistory.setCreatedAt(System.currentTimeMillis());
            parkingHistories.add(parkingHistory);
        }

        mongoTemplate.insertAll(parkingHistories);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-histories")
    public ResponseEntity<BaseResponse<List<ParkingHistory>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "createdAt=-1") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        List<ParkingHistory> parkingHistories = new QueryExecutor<>(mongoTemplate, ParkingHistory.class)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingHistory.parkingStationId)
                .addQuery(KParkingHistory.parkingStationId, SupportedOperator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-histories/{parkingHistoryId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        ParkingHistory parkingHistory = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingHistory.parkingStationId).is(parkingStationId).and(KParkingHistory.id).is(parkingHistoryId)
        ), ParkingHistory.class);
        if (isNull(parkingHistory)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingHistoryId));

        ObjectId fileId = parkingHistory.getImageInFileId();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "image/jpeg" : metadata.getString("contentType")))
                .body(resource);
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-histories/{parkingHistoryId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        ParkingHistory parkingHistory = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingHistory.parkingStationId).is(parkingStationId).and(KParkingHistory.id).is(parkingHistoryId)
        ), ParkingHistory.class);
        if (isNull(parkingHistory)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingHistoryId));

        ObjectId fileId = parkingHistory.getImageOutFileId();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "image/jpeg" : metadata.getString("contentType")))
                .body(resource);
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-histories/{parkingHistoryId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        ParkingHistory parkingHistory = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingHistory.parkingStationId).is(parkingStationId).and(KParkingHistory.id).is(parkingHistoryId)
        ), ParkingHistory.class);
        if (isNull(parkingHistory)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingHistoryId));

        ObjectId fileId = parkingHistory.getOverviewImageInFileId();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "image/jpeg" : metadata.getString("contentType")))
                .body(resource);
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-histories/{parkingHistoryId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.headquarterId).is(headquarterId).and(KParkingStation.id).is(parkingStationId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));

        ParkingHistory parkingHistory = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingHistory.parkingStationId).is(parkingStationId).and(KParkingHistory.id).is(parkingHistoryId)
        ), ParkingHistory.class);
        if (isNull(parkingHistory)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).parkingHistories(parkingHistoryId));

        ObjectId fileId = parkingHistory.getOverviewImageOutFileId();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "image/jpeg" : metadata.getString("contentType")))
                .body(resource);
    }
}
