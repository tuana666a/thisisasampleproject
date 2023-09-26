package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QTspParkingHistory;
import vn.parkngo.cloud.backend.models.UTspParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.TspParkingHistory;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryImageRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspParkingHistoryRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationTspParkingHistoryController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private SimpleTspParkingHistoryRepository simpleTspParkingHistoryRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @Deprecated
    @PostMapping("/{parkingStationId}/tsp/parking-histories")
    public ResponseEntity<BaseResponse<?>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<TspParkingHistory> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        List<vn.parkngo.cloud.backend.models.TspParkingHistory> parkingHistories = bodies.getData().stream().map(body -> {
            vn.parkngo.cloud.backend.models.TspParkingHistory tspParkingHistory = new vn.parkngo.cloud.backend.models.TspParkingHistory();

            tspParkingHistory.setId(body.getId());
            tspParkingHistory.setParking_station_id(parkingStationObjectId);
            tspParkingHistory.setHeadquarter_id(parkingStation.getHeadquarterId());
            tspParkingHistory.setUv_id(body.getUv_id());

            tspParkingHistory.setLane_id(body.getLane_id());

            tspParkingHistory.setUid_camera_service_in(body.getUid_camera_service_in());
            tspParkingHistory.setWarning_in(body.getWarning_in());
            tspParkingHistory.setAllowed_in_by(body.getAllowed_in_by());
            tspParkingHistory.setAllowed_in_at(body.getAllowed_in_at());
            tspParkingHistory.setAllowed_in_time(body.getAllowed_in_time());
            tspParkingHistory.setImage_in_path(body.getImage_in_path());
            tspParkingHistory.setOverview_image_in_path(body.getOverview_image_in_path());

            tspParkingHistory.setUid_camera_service_out(body.getUid_camera_service_out());
            tspParkingHistory.setWarning_out(body.getWarning_out());
            tspParkingHistory.setAllowed_out_by(body.getAllowed_out_by());
            tspParkingHistory.setAllowed_out_at(body.getAllowed_out_at());
            tspParkingHistory.setOverview_image_out_path(body.getOverview_image_out_path());

            tspParkingHistory.setMethod(body.getMethod());
            tspParkingHistory.setMoney(body.getMoney());

            tspParkingHistory.setStatus(body.getStatus());

            tspParkingHistory.setPlate(body.getPlate());
            return tspParkingHistory;
        }).collect(Collectors.toList());

        simpleTspParkingHistoryRepository.saveAll(parkingHistories);
        parkingHistories.forEach(x -> {
            rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY, x);
            rabbitTemplate.convertAndSend(QueueName.UPDATE_PARKING_CARD_LAST_IMAGE_FROM_TSP_PARKING_HISTORY, x);
        });
        return ResponseEntity.ok(BaseResponse.success());
    }

    @Deprecated
    @PutMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/image-in/file")
    public ResponseEntity<BaseResponse<?>> updateImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspParkingHistory q = QTspParkingHistory.tspParkingHistory;
        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElse(new vn.parkngo.cloud.backend.models.TspParkingHistory(parkingHistoryId, parkingStationObjectId, parkingStation.getHeadquarterId()));

        String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/image-in";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(parkingHistory.getImage_in_file_id());

        parkingHistory.setImage_in_file_id(fileId);

        simpleTspParkingHistoryRepository.save(parkingHistory);
        MapTspParkingHistoryImageRequest mapRequest = new MapTspParkingHistoryImageRequest();
        mapRequest.setTspParkingHistoryId(parkingHistoryId);
        mapRequest.setImageInFileId(fileId);
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_IMAGE_IN, mapRequest);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @Deprecated
    @GetMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/image-in/file")
    public ResponseEntity<Resource> getImageIn(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(QTspParkingHistory.tspParkingHistory.id.eq(parkingHistoryId)
                        .and(QTspParkingHistory.tspParkingHistory.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

        ObjectId fileId = parkingHistory.getImage_in_file_id();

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

    @Deprecated
    @PutMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/image-out/file")
    public ResponseEntity<BaseResponse<?>> updateImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspParkingHistory q = QTspParkingHistory.tspParkingHistory;
        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElse(new vn.parkngo.cloud.backend.models.TspParkingHistory(parkingHistoryId, parkingStationObjectId, parkingStation.getHeadquarterId()));

        String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/image-in";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(parkingHistory.getImage_out_file_id());

        parkingHistory.setImage_out_file_id(fileId);

        simpleTspParkingHistoryRepository.save(parkingHistory);
        MapTspParkingHistoryImageRequest mapRequest = new MapTspParkingHistoryImageRequest();
        mapRequest.setTspParkingHistoryId(parkingHistoryId);
        mapRequest.setImageOutFileId(fileId);
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_IMAGE_OUT, mapRequest);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @Deprecated
    @GetMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/image-out/file")
    public ResponseEntity<Resource> getImageOut(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(QTspParkingHistory.tspParkingHistory.id.eq(parkingHistoryId)
                        .and(QTspParkingHistory.tspParkingHistory.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

        ObjectId fileId = parkingHistory.getImage_out_file_id();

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

    @Deprecated
    @PutMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/overview-image-in/file")
    public ResponseEntity<BaseResponse<?>> updateOverviewImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspParkingHistory q = QTspParkingHistory.tspParkingHistory;
        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElse(new vn.parkngo.cloud.backend.models.TspParkingHistory(parkingHistoryId, parkingStationObjectId, parkingStation.getHeadquarterId()));

        String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/overview-image-in";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(parkingHistory.getOverview_image_in_file_id());

        parkingHistory.setOverview_image_in_file_id(fileId);

        simpleTspParkingHistoryRepository.save(parkingHistory);
        MapTspParkingHistoryImageRequest mapRequest = new MapTspParkingHistoryImageRequest();
        mapRequest.setTspParkingHistoryId(parkingHistoryId);
        mapRequest.setOverviewImageInFileId(fileId);
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_OVERVIEW_IMAGE_IN, mapRequest);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @Deprecated
    @GetMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageIn(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(QTspParkingHistory.tspParkingHistory.id.eq(parkingHistoryId)
                        .and(QTspParkingHistory.tspParkingHistory.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

        ObjectId fileId = parkingHistory.getOverview_image_in_file_id();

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

    @Deprecated
    @PutMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/overview-image-out/file")
    public ResponseEntity<BaseResponse<?>> updateOverviewImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        QTspParkingHistory q = QTspParkingHistory.tspParkingHistory;
        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryId).and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElse(new vn.parkngo.cloud.backend.models.TspParkingHistory(parkingHistoryId, parkingStationObjectId, parkingStation.getHeadquarterId()));

        String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/image-in";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(parkingHistory.getOverview_image_out_file_id());

        parkingHistory.setOverview_image_out_file_id(fileId);

        simpleTspParkingHistoryRepository.save(parkingHistory);
        MapTspParkingHistoryImageRequest mapRequest = new MapTspParkingHistoryImageRequest();
        mapRequest.setTspParkingHistoryId(parkingHistoryId);
        mapRequest.setOverviewImageOutFileId(fileId);
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_OVERVIEW_IMAGE_OUT, mapRequest);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @Deprecated
    @GetMapping("/{parkingStationId}/tsp/parking-histories/{parkingHistoryId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOut(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        vn.parkngo.cloud.backend.models.TspParkingHistory parkingHistory = simpleTspParkingHistoryRepository
                .findOne(QTspParkingHistory.tspParkingHistory.id.eq(parkingHistoryId)
                        .and(QTspParkingHistory.tspParkingHistory.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingHistoryId)));

        ObjectId fileId = parkingHistory.getOverview_image_out_file_id();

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

    @Deprecated
    @GetMapping("/{parkingStationId}/tsp/parking-histories")
    public ResponseEntity<BaseResponse<List<vn.parkngo.cloud.backend.models.TspParkingHistory>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<vn.parkngo.cloud.backend.models.TspParkingHistory> parkingHistories = new QueryExecutor<>(vn.parkngo.cloud.backend.models.TspParkingHistory.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UTspParkingHistory.parking_station_id)
                        .and(CriteriaBuilder.from(UTspParkingHistory.parking_station_id, "==", parkingStationObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }
}
