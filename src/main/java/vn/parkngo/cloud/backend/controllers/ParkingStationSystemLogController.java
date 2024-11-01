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
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.TspSystemLog;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateParkingStationSystemLogRequest;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.ParkingStationService;
import java.io.IOException;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class ParkingStationSystemLogController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;
    private @Autowired GridFsTemplate gridFsTemplate;
    private @Autowired ParkingStationService parkingStationService;

    @PostMapping("/parking-stations/{parkingStationId}/system-log")
    public ResponseEntity<BaseResponse<TspSystemLog>> createSystemLogText(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateParkingStationSystemLogRequest body
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        TspSystemLog systemLog = new TspSystemLog();
        systemLog.setParkingStationId(parkingStationId);
        systemLog.setTimestamp(body.getTimestamp());
        systemLog.setContent(body.getContent());
        systemLog.setCreatedAt(System.currentTimeMillis());

        mongoTemplate.save(systemLog, parkingStationService.getThenCorrectTspSystemLogCollectionName(parkingStation));
        return ResponseEntity.ok(BaseResponse.success(systemLog));
    }

    @PostMapping("/parking-stations/{parkingStationId}/system-log/file")
    public ResponseEntity<BaseResponse<TspSystemLog>> createSystemLogFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("timestamp") Long timestamp
    ) throws SafeException, IOException {
        authService.hasActionName("Post", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));

        if (file == null) {
            throw new NoFileUploadException("file");
        }
        String fileName = parkingStation.getRns() + "/system-log/file";
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), fileName, metadata);

        TspSystemLog systemLog = new TspSystemLog();
        systemLog.setParkingStationId(parkingStationId);
        systemLog.setTimestamp(timestamp);
        systemLog.setFileId(fileId);
        systemLog.setCreatedAt(System.currentTimeMillis());

        mongoTemplate.save(systemLog, parkingStationService.getThenCorrectTspSystemLogCollectionName(parkingStation));
        return ResponseEntity.ok(BaseResponse.success(systemLog));
    }

    @GetMapping("/parking-stations/{parkingStationId}/system-logs/{systemLogId}")
    public ResponseEntity<BaseResponse<TspSystemLog>> findById(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("systemLogId") String systemLogId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        TspSystemLog systemLog = mongoTemplate.findById(systemLogId, TspSystemLog.class, parkingStationService.getThenCorrectTspSystemLogCollectionName(parkingStation));
        if (isNull(systemLog)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).systemLogs(systemLogId));
        return ResponseEntity.ok(BaseResponse.success(systemLog));
    }

    @GetMapping("/parking-stations/{parkingStationId}/system-logs/{systemLogId}/file")
    public ResponseEntity<Resource> getSystemLogFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("systemLogId") String systemLogId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().parkingStations(parkingStationId));
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));

        TspSystemLog systemLog = mongoTemplate.findById(systemLogId, TspSystemLog.class, parkingStationService.getThenCorrectTspSystemLogCollectionName(parkingStation));
        if (isNull(systemLog)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).systemLogs(systemLogId));

        ObjectId fileId = systemLog.getFileId();
        if (fileId == null) throw new FileIdIsNullException();

        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(fileId)));
        if (file == null) return ResponseEntity.notFound().build();

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "text/plain" : metadata.getString("contentType")))
                .body(resource);
    }
}
