package vn.parkngo.cloud.backend.controllers;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyMessage2;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;

import java.io.IOException;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationTspUpstreamController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;
    private @Autowired RabbitTemplate rabbitTemplate;

    @PostMapping("/parking-stations/{parkingStationId}/tsp-upstream/abnormal-parking-histories/op-logs")
    public ResponseEntity<BaseResponse<?>> createManyAbnormalHistories(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<Op<Object>> bodies
    ) throws SafeException {
        TspUpstreamOpLogAbnormalParkingHistory opLog = new TspUpstreamOpLogAbnormalParkingHistory();
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setParkingStationId(parkingStationId);
        opLog.setOps(bodies.getData());
        mongoTemplate.save(opLog);
        // TODO: send to queue to process later
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PostMapping("/parking-stations/{parkingStationId}/tsp-upstream/parking-histories/op-logs")
    public ResponseEntity<BaseResponse<?>> createManyParkingHistories(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<Op<Object>> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        TspUpstreamOpLogParkingHistory opLog = new TspUpstreamOpLogParkingHistory();
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setParkingStationId(parkingStationId);
        opLog.setOps(bodies.getData());
        mongoTemplate.save(opLog);
        ManyMessage2<Object> message = new ManyMessage2<>();
        message.setParkingStationId(parkingStationId);
        message.setData(bodies.getData().stream().map(x -> x.getObject()).collect(Collectors.toList()));
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY_V2, message);
        // TODO: update parking card text data when upload tsp parking history
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/parking-stations/{parkingStationId}/tsp-upstream/parking-histories/{parkingHistoryId}/images/op-logs")
    public ResponseEntity<BaseResponse<?>> updateHistoryImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam MultiValueMap<String, MultipartFile> formData
    ) throws SafeException, IOException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        TspUpstreamOpLogParkingHistoryImage imageOpLog = new TspUpstreamOpLogParkingHistoryImage();
        imageOpLog.setParkingStationId(parkingStationId);
        imageOpLog.setHeadquarterId(parkingStation.getHeadquarterId());
        imageOpLog.setTspParkingHistoryId(parkingHistoryId);
        MultipartFile imageInFile = formData.getFirst("imageInFile");
        MultipartFile imageOutFile = formData.getFirst("imageOutFile");
        MultipartFile overviewImageInFile = formData.getFirst("overviewImageInFile");
        MultipartFile overviewImageOutFile = formData.getFirst("overviewImageOutFile");
        if (imageInFile != null) {
            String filename = NS.builder().tspParkingHistories(parkingHistoryId).build() + "/image-in";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageInFile.getInputStream(), filename, metadata);
            imageOpLog.setImageInFileId(fileId);
        }
        if (imageOutFile != null) {
            String filename = NS.builder().tspParkingHistories(parkingHistoryId).build() + "/image-out";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageOutFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageOutFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageOutFile.getInputStream(), filename, metadata);
            imageOpLog.setImageOutFileId(fileId);
        }
        if (overviewImageInFile != null) {
            String filename = NS.builder().tspParkingHistories(parkingHistoryId).build() + "/overview-image-in";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(overviewImageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", overviewImageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(overviewImageInFile.getInputStream(), filename, metadata);
            imageOpLog.setOverviewImageInFileId(fileId);
        }
        if (overviewImageOutFile != null) {
            String filename = NS.builder().tspParkingHistories(parkingHistoryId).build() + "/overview-image-out";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(overviewImageOutFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", overviewImageOutFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(overviewImageOutFile.getInputStream(), filename, metadata);
            imageOpLog.setOverviewImageOutFileId(fileId);
        }
        mongoTemplate.save(imageOpLog);
        // TODO update card image when upload tsp history image
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_IMAGE, imageOpLog);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PostMapping("/parking-stations/{parkingStationId}/tsp-upstream/user-vehicles/op-logs")
    public ResponseEntity<BaseResponse<?>> createManyUserVechiclesV2(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<Op<Object>> bodies
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId)
                .orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        TspUpstreamOpLogUserVehicle opLog = new TspUpstreamOpLogUserVehicle();
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setParkingStationId(parkingStationId);
        opLog.setOps(bodies.getData());
        mongoTemplate.save(opLog);
        ManyMessage2<Object> message = new ManyMessage2<>();
        message.setParkingStationId(parkingStationId);
        message.setData(bodies.getData().stream().map(x -> x.getObject()).collect(Collectors.toList()));
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_USER_VEHICLE_TO_PARKING_CARD_V2, message);
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_USER_VEHICLE_TO_END_USER_ACCOUNT_V2, message);
        return ResponseEntity.ok(BaseResponse.success());
    }
}
