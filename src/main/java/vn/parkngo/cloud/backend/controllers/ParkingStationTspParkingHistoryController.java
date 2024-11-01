package vn.parkngo.cloud.backend.controllers;

import static java.util.Objects.isNull;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Optional;
import java.util.List;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KTspParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspParkingHistory;
import vn.parkngo.cloud.backend.models.UpdateTspParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.MapTspParkingHistoryMessage;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationTspParkingHistoryController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired GridFsTemplate gridFsTemplate;
    private @Autowired SimpleGridFsService gridFsService;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired ParkingStationService parkingStationService;
    private @Autowired AuthService authService;

    @PostMapping("/parking-stations/{parkingStationId}/tsp-parking-histories/{historyId}")
    public ResponseEntity<BaseResponse<Long>> upsertById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId,
            @RequestBody LinkedHashMap<String, ?> raw) throws SafeException {
        authService.hasActionName("Post", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        // to avoid duplicate correct parking station message
        var collectionName = parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation);
        var updateResult = mongoTemplate.upsert(new Query(Criteria.where(KTspParkingHistory.id).is(historyId)),
                UpdateTspParkingHistory.builder().raw(raw).build(),
                TspParkingHistory.class,
                collectionName);
        // TODO: update parking card text data when upload tsp parking history
        TspParkingHistory tspParkingHistory = mongoTemplate.findById(historyId, TspParkingHistory.class, collectionName);
        var message = new MapTspParkingHistoryMessage();
        message.setParkingStation(parkingStation);
        message.setParkingStationId(parkingStationId);
        message.setTspParkingHistory(tspParkingHistory);
        rabbitTemplate.convertAndSend(QueueName.mapTspParkingHistory, message);
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/parking-stations/{parkingStationId}/tsp-parking-histories")
    public ResponseEntity<BaseResponse<List<TspParkingHistory>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        var parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));

        List<TspParkingHistory> histories = new QueryExecutor<>(mongoTemplate, TspParkingHistory.class,
                parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation))
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(histories));
    }

    @GetMapping("/parking-stations/{parkingStationId}/tsp-parking-histories/{historyId}")
    public ResponseEntity<BaseResponse<TspParkingHistory>> getById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        TspParkingHistory tspParkingHistory = mongoTemplate.findById(historyId, TspParkingHistory.class,
                parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation));
        if (isNull(tspParkingHistory))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingHistories(historyId));
        return ResponseEntity.ok(BaseResponse.success(tspParkingHistory));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/tsp-parking-histories/{historyId}")
    public ResponseEntity<BaseResponse<Long>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId) throws SafeException {
        authService.hasActionName("Delete", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        var deleteResult = mongoTemplate.remove(
                new Query(Criteria.where(KTspParkingHistory.id).is(historyId)),
                TspParkingHistory.class,
                parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation));
        // TODO: what happen when we delete the tsp parking history
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp-parking-histories/{historyId}/images/files")
    public ResponseEntity<BaseResponse<Long>> updateImageFiles(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId,
            @RequestParam MultiValueMap<String, MultipartFile> formData) throws SafeException, IOException {
        authService.hasActionName("Put", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        var tspParkingHistory = mongoTemplate.findById(historyId, TspParkingHistory.class,
                parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation));
        if (isNull(tspParkingHistory))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingHistories(historyId));

        MultipartFile imageInFile = formData.getFirst("imageInFile");
        MultipartFile imageOutFile = formData.getFirst("imageOutFile");
        MultipartFile overviewImageInFile = formData.getFirst("overviewImageInFile");
        MultipartFile overviewImageOutFile = formData.getFirst("overviewImageOutFile");
        UpdateTspParkingHistory updater = UpdateTspParkingHistory.builder();
        if (imageInFile != null) {
            String filename = NS.builder().tspParkingHistories(historyId).build() + "/image-in";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageInFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getImageInFileId());
            updater.imageInFileId(fileId);
        }
        if (imageOutFile != null) {
            String filename = NS.builder().tspParkingHistories(historyId).build() + "/image-out";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageOutFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageOutFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageOutFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getImageOutFileId());
            updater.imageOutFileId(fileId);
        }
        if (overviewImageInFile != null) {
            String filename = NS.builder().tspParkingHistories(historyId).build() + "/overview-image-in";
            Document metadata = new Document();
            metadata.append("contentType",
                    Optional.ofNullable(overviewImageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", overviewImageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(overviewImageInFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getOverviewImageInFileId());
            updater.overviewImageInFileId(fileId);
        }
        if (overviewImageOutFile != null) {
            String filename = NS.builder().tspParkingHistories(historyId).build() + "/overview-image-out";
            Document metadata = new Document();
            metadata.append("contentType",
                    Optional.ofNullable(overviewImageOutFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", overviewImageOutFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(overviewImageOutFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getOverviewImageOutFileId());
            updater.overviewImageOutFileId(fileId);
        }
        var updateResult = mongoTemplate.updateFirst(new Query(Criteria.where(KTspParkingHistory.id).is(historyId)),
                updater.build(),
                TspParkingHistory.class,
                parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation));
        // TODO update card image when upload tsp history image
        tspParkingHistory = mongoTemplate.findById(historyId, TspParkingHistory.class,
                parkingStationService.getThenCorrectTspParkingHistoryCollectionName(parkingStation));
        rabbitTemplate.convertAndSend(QueueName.mapTspParkingHistoryImage, tspParkingHistory);
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }
}
