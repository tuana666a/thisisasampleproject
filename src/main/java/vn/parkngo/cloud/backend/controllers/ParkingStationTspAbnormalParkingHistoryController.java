package vn.parkngo.cloud.backend.controllers;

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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.mongodb.client.result.UpdateResult;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import static java.util.Objects.isNull;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationTspAbnormalParkingHistoryController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired GridFsTemplate gridFsTemplate;
    private @Autowired SimpleGridFsService gridFsService;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired ParkingStationService parkingStationService;

    @PostMapping("/parking-stations/{parkingStationId}/tsp-abnormal-parking-histories/{historyId}")
    public ResponseEntity<BaseResponse<Long>> upsertById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId,
            @RequestBody LinkedHashMap<String, ?> raw) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        var collectionName = parkingStationService.getThenCorrectTspAbnormalParkingHistoryCollectionName(parkingStation);
        UpdateResult updateResult = mongoTemplate.upsert(
                new Query(Criteria.where(KTspAbnormalParkingHistory.id).is(historyId)),
                UpdateTspAbnormalParkingHistory.builder().parkingStationId(parkingStationId).raw(raw).build(),
                TspAbnormalParkingHistory.class,
                collectionName);
        // TODO: map parking history?
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/parking-stations/{parkingStationId}/tsp-abnormal-parking-histories/{historyId}")
    public ResponseEntity<BaseResponse<TspAbnormalParkingHistory>> getById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        TspAbnormalParkingHistory tspParkingHistory = mongoTemplate.findById(
                new Query(Criteria.where(KTspAbnormalParkingHistory.id).is(historyId)),
                TspAbnormalParkingHistory.class,
                parkingStationService.getThenCorrectTspAbnormalParkingHistoryCollectionName(parkingStation));
        if (isNull(tspParkingHistory))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspAbnormalParkingHistories(historyId));
        return ResponseEntity.ok(BaseResponse.success(tspParkingHistory));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/tsp-abnormal-parking-histories/{historyId}")
    public ResponseEntity<BaseResponse<Long>> deleteById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId) throws SafeException {
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        var deleteResult = mongoTemplate.remove(
                new Query(Criteria.where(KTspAbnormalParkingHistory.id).is(historyId)),
                TspAbnormalParkingHistory.class,
                parkingStationService.getThenCorrectTspAbnormalParkingHistoryCollectionName(parkingStation));
        return ResponseEntity.ok(BaseResponse.success(deleteResult.getDeletedCount()));
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp-abnormal-parking-histories/{historyId}/images/files")
    public ResponseEntity<BaseResponse<?>> updateHistoryImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("historyId") String historyId,
            @RequestParam MultiValueMap<String, MultipartFile> formData) throws SafeException, IOException {
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        TspAbnormalParkingHistory tspParkingHistory = mongoTemplate.findById(
                new Query(Criteria.where(KTspAbnormalParkingHistory.id).is(historyId)),
                TspAbnormalParkingHistory.class,
                parkingStationService.getThenCorrectTspAbnormalParkingHistoryCollectionName(parkingStation));
        if (isNull(tspParkingHistory))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspAbnormalParkingHistories(historyId));

        MultipartFile imageInFile = formData.getFirst("imageInFile");
        MultipartFile imageOutFile = formData.getFirst("imageOutFile");
        MultipartFile overviewImageInFile = formData.getFirst("overviewImageInFile");
        MultipartFile overviewImageOutFile = formData.getFirst("overviewImageOutFile");
        if (imageInFile != null) {
            String filename = NS.builder().tspAbnormalParkingHistories(historyId).build() + "/image-in";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageInFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getImageInFileId());
            tspParkingHistory.setImageInFileId(fileId);
        }
        if (imageOutFile != null) {
            String filename = NS.builder().tspAbnormalParkingHistories(historyId).build() + "/image-out";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageOutFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageOutFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageOutFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getImageOutFileId());
            tspParkingHistory.setImageOutFileId(fileId);
        }
        if (overviewImageInFile != null) {
            String filename = NS.builder().tspAbnormalParkingHistories(historyId).build() + "/overview-image-in";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(overviewImageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", overviewImageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(overviewImageInFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getOverviewImageInFileId());
            tspParkingHistory.setOverviewImageInFileId(fileId);
        }
        if (overviewImageOutFile != null) {
            String filename = NS.builder().tspAbnormalParkingHistories(historyId).build() + "/overview-image-out";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(overviewImageOutFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", overviewImageOutFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(overviewImageOutFile.getInputStream(), filename, metadata);
            gridFsService.deleteById(tspParkingHistory.getOverviewImageOutFileId());
            tspParkingHistory.setOverviewImageOutFileId(fileId);
        }
        mongoTemplate.save(tspParkingHistory, parkingStationService.getThenCorrectTspAbnormalParkingHistoryCollectionName(parkingStation));
        // TODO update card image when upload tsp history image
        // rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_IMAGE,
        // tspParkingHistory);
        return ResponseEntity.ok(BaseResponse.success());
    }
}
