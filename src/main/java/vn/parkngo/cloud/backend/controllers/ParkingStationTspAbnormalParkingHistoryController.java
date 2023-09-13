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
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QTspAbnormalParkingHistory;
import vn.parkngo.cloud.backend.models.TspAbnormalParkingHistory;
import vn.parkngo.cloud.backend.models.UTspAbnormalParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspAbnormalParkingHistoryRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationTspAbnormalParkingHistoryController {
    @Autowired
    private SimpleTspAbnormalParkingHistoryRepository simpleTspAbnormalParkingHistoryRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @PostMapping("/{parkingStationId}/tsp/abnormal-parking-histories")
    public ResponseEntity<BaseResponse<?>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<TspAbnormalParkingHistory> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<TspAbnormalParkingHistory> abnormalParkingHistories = bodies.getData().stream().map(body -> {
            TspAbnormalParkingHistory tspAbnormalParkingHistory = new TspAbnormalParkingHistory();
            tspAbnormalParkingHistory.setId(body.getId());
            tspAbnormalParkingHistory.setParking_station_id(parkingStationObjectId);
            tspAbnormalParkingHistory.setLane_id(body.getLane_id());
            tspAbnormalParkingHistory.setMessage(body.getMessage());
            tspAbnormalParkingHistory.setHistory_id(body.getHistory_id());
            tspAbnormalParkingHistory.setIs_abnormal(body.getIs_abnormal());
            tspAbnormalParkingHistory.setUid_camera_service(body.getUid_camera_service());
            tspAbnormalParkingHistory.setImage_path(body.getImage_path());
            tspAbnormalParkingHistory.setUid_camera_service_overview(body.getUid_camera_service_overview());
            tspAbnormalParkingHistory.setActor(body.getActor());
            tspAbnormalParkingHistory.setTime(body.getTime());
            return tspAbnormalParkingHistory;
        }).collect(Collectors.toList());

        simpleTspAbnormalParkingHistoryRepository.saveAll(abnormalParkingHistories);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/tsp/abnormal-parking-histories")
    public ResponseEntity<BaseResponse<List<TspAbnormalParkingHistory>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<TspAbnormalParkingHistory> parkingHistories = new QueryExecutor<>(TspAbnormalParkingHistory.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UTspAbnormalParkingHistory.parking_station_id)
                        .and(CriteriaBuilder.from(UTspAbnormalParkingHistory.parking_station_id, "==", parkingStationObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }

    @PutMapping("/{parkingStationId}/tsp/abnormal-parking-histories/{parkingHistoryId}/image/file")
    public ResponseEntity<BaseResponse<?>> updateImage(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspAbnormalParkingHistory q = QTspAbnormalParkingHistory.tspAbnormalParkingHistory;
        TspAbnormalParkingHistory parkingHistory = simpleTspAbnormalParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElse(new TspAbnormalParkingHistory(parkingHistoryId, parkingStationObjectId, parkingStation.getHeadquarterId()));

        String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/image";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(parkingHistory.getImage_file_id());

        parkingHistory.setImage_file_id(fileId);

        simpleTspAbnormalParkingHistoryRepository.save(parkingHistory);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/tsp/abnormal-parking-histories/{parkingHistoryId}/image/file")
    public ResponseEntity<Resource> getImage(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspAbnormalParkingHistory q = QTspAbnormalParkingHistory.tspAbnormalParkingHistory;
        TspAbnormalParkingHistory parkingHistory = simpleTspAbnormalParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspAbnormalParkingHistories(parkingHistoryId)));

        ObjectId fileId = parkingHistory.getImage_file_id();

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

    @PutMapping("/{parkingStationId}/tsp/abnormal-parking-histories/{parkingHistoryId}/overview-image/file")
    public ResponseEntity<BaseResponse<?>> updateOverviewImage(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspAbnormalParkingHistory q = QTspAbnormalParkingHistory.tspAbnormalParkingHistory;
        TspAbnormalParkingHistory parkingHistory = simpleTspAbnormalParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElse(new TspAbnormalParkingHistory(parkingHistoryId, parkingStationObjectId, parkingStation.getHeadquarterId()));

        String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/image";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(parkingHistory.getOverview_image_file_id());

        parkingHistory.setOverview_image_file_id(fileId);

        simpleTspAbnormalParkingHistoryRepository.save(parkingHistory);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/tsp/abnormal-parking-histories/{parkingHistoryId}/overview-image/file")
    public ResponseEntity<Resource> getOverviewImage(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspAbnormalParkingHistory q = QTspAbnormalParkingHistory.tspAbnormalParkingHistory;
        TspAbnormalParkingHistory parkingHistory = simpleTspAbnormalParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspAbnormalParkingHistories(parkingHistoryId)));

        ObjectId fileId = parkingHistory.getOverview_image_file_id();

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
