package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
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
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.UpdateParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingHistoryRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingHistoryRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.LinkedList;
import java.util.List;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingHistoryController {
    @Autowired
    private SimpleParkingHistoryRepository simpleParkingHistoryRepository;
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;
    private @Autowired AuthService authService;


    @PostMapping("/{parkingStationId}/parking-histories")
    public ResponseEntity<BaseResponse<?>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateParkingHistoryRequest> bodies
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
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

        simpleParkingHistoryRepository.saveAll(parkingHistories);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/parking-histories")
    public ResponseEntity<BaseResponse<List<ParkingHistory>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "createdAt=-1") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().parkingStations(parkingStationId));

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingHistory> parkingHistories = new QueryExecutor<>(mongoTemplate, ParkingHistory.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingHistory.parkingStationId)
                .addCriteriaPart(KParkingHistory.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }

    @GetMapping("/{parkingStationId}/parking-histories/{parkingHistoryId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().parkingStations(parkingStationId));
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

    @GetMapping("/{parkingStationId}/parking-histories/{parkingHistoryId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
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

    @GetMapping("/{parkingStationId}/parking-histories/{parkingHistoryId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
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

    @GetMapping("/{parkingStationId}/parking-histories/{parkingHistoryId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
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
