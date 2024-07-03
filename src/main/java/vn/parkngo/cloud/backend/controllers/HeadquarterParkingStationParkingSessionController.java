package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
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
import vn.parkngo.cloud.backend.models.KParkingSession;
import vn.parkngo.cloud.backend.models.ParkingSession;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationParkingSessionController {
    private @Autowired AuthService authService;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired GridFsTemplate gridFsTemplate;

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions")
    public ResponseEntity<BaseResponse<List<ParkingSession>>> findParkingSessions(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingSession> parkingSessions = new QueryExecutor<>(mongoTemplate, ParkingSession.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KParkingSession.parkingStationId)
                .addCriteriaPart(KParkingSession.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(parkingSessions));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/image-in/file")
    public ResponseEntity<Resource> getParkingSessionImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getImageInFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/image-out/file")
    public ResponseEntity<Resource> getParkingSessionImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getImageOutFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-in/file")
    public ResponseEntity<Resource> getParkingSessionOverviewImageInFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getOverviewImageInFileId();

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-out/file")
    public ResponseEntity<Resource> getParkingSessionOverviewImageOutFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingSession parkingSession = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingSession.headquarterId).is(headquarterId)
                        .and(KParkingSession.parkingStationId).is(parkingStationId)
                        .and(KParkingSession.id).is(parkingSessionId)
        ), ParkingSession.class);
        if (isNull(parkingSession)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).parkingHistories(parkingSessionId));

        ObjectId fileId = parkingSession.getOverviewImageOutFileId();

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
