package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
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
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingHistoryRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingHistoryRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaRequest;

import java.util.LinkedList;
import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingHistoryController {
    @Autowired
    private SimpleParkingHistoryRepository simpleParkingHistoryRepository;
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @PostMapping("/{parkingStationId}/parking-histories")
    public ResponseEntity<BaseResponse<?>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateParkingHistoryRequest> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        List<ParkingHistory> parkingHistories = new LinkedList<>();

        for (CreateParkingHistoryRequest body : bodies.getData()) {
            ParkingHistory parkingHistory = new ParkingHistory();

            parkingHistory.setParkingStationId(parkingStationObjectId);
            parkingHistory.setHeadquarterId(parkingStation.getHeadquarterId());
            parkingHistory.setParkingStationName(parkingStation.getName());
            parkingHistory.setParkingStationAddress(parkingStation.getAddress());
            parkingHistory.setParkingStationMapUrl(parkingStation.getMapUrl());
            parkingHistory.setParkingStationLatitude(parkingStation.getLatitude());
            parkingHistory.setParkingStationLongitude(parkingStation.getLongitude());

            parkingHistory.setType(body.getType());

            parkingHistory.setParkingCardId(ObjectIdUtils.optionalObjectId(body.getParkingCardId()));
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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "createdAt=-1") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException, AutoMapperException {
        String accountId = SecurityContextUtils.getAuthentication().accountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<ParkingHistory> parkingHistories = new QueryExecutor<>(ParkingHistory.class)
                .queries(queries)
                .dropKey("parkingStationId")
                .and(CriteriaRequest.from("parkingStationId", "==", parkingStationObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }

    @GetMapping("/{parkingStationId}/parking-histories/{parkingHistoryId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingHistoryObjectId = ObjectIdUtils.requireObjectId(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingHistoryObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingHistoryObjectId = ObjectIdUtils.requireObjectId(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingHistoryObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingHistoryObjectId = ObjectIdUtils.requireObjectId(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingHistoryObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingHistoryObjectId = ObjectIdUtils.requireObjectId(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingHistoryObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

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
