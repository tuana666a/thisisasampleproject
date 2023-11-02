package vn.parkngo.cloud.backend.controllers;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspUpstreamOpLogParkingHistory;
import vn.parkngo.cloud.backend.models.TspUpstreamOpLogParkingHistoryImage;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyMessage2;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import java.io.IOException;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationTspUpstreamParkingHistoryController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @PostMapping("/{parkingStationId}/tsp-upstream/parking-histories/op-logs")
    public ResponseEntity<BaseResponse<?>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<Op<Object>> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        TspUpstreamOpLogParkingHistory opLog = new TspUpstreamOpLogParkingHistory();
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setParkingStationId(parkingStationObjectId);
        opLog.setOps(bodies.getData());
        mongoTemplate.save(opLog);
        ManyMessage2<Object> message = new ManyMessage2<>();
        message.setParkingStationId(parkingStationObjectId);
        message.setData(bodies.getData().stream().map(x -> x.getObject()).collect(Collectors.toList()));
        rabbitTemplate.convertAndSend(QueueName.MAP_TSP_PARKING_HISTORY_TO_PARKING_HISTORY_V2, message);
        // TODO: update parking card text data when upload tsp parking history
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp-upstream/parking-histories/{parkingHistoryId}/images/op-logs")
    public ResponseEntity<BaseResponse<?>> updateImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingHistoryId") String parkingHistoryId,
            @RequestParam("imageInFile") MultipartFile imageInFile,
            @RequestParam("imageOutFile") MultipartFile imageOutFile,
            @RequestParam("overviewImageInFile") MultipartFile overviewImageInFile,
            @RequestParam("overviewImageOutFile") MultipartFile overviewImageOutFile
    ) throws SafeException, IOException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        TspUpstreamOpLogParkingHistoryImage imageOpLog = new TspUpstreamOpLogParkingHistoryImage();
        imageOpLog.setParkingStationId(parkingStationObjectId);
        imageOpLog.setHeadquarterId(parkingStation.getHeadquarterId());
        imageOpLog.setTspParkingHistoryId(parkingHistoryId);
        if (imageInFile != null) {
            String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/image-in";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageInFile.getInputStream(), filename, metadata);
            imageOpLog.setImageInFileId(fileId);
        }
        if (imageOutFile != null) {
            String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/image-out";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(imageOutFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", imageOutFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(imageOutFile.getInputStream(), filename, metadata);
            imageOpLog.setImageOutFileId(fileId);
        }
        if (overviewImageInFile != null) {
            String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/overview-image-in";
            Document metadata = new Document();
            metadata.append("contentType", Optional.ofNullable(overviewImageInFile.getContentType()).orElse("image/jpeg"));
            metadata.append("originalFileName", overviewImageInFile.getOriginalFilename());
            metadata.append("createdAt", System.currentTimeMillis());
            ObjectId fileId = gridFsTemplate.store(overviewImageInFile.getInputStream(), filename, metadata);
            imageOpLog.setOverviewImageInFileId(fileId);
        }
        if (overviewImageOutFile != null) {
            String filename = NS.create().tspParkingHistories(parkingHistoryId).build() + "/overview-image-out";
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
}
