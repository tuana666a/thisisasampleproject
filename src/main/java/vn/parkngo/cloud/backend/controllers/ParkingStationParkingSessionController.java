package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import vn.parkngo.cloud.backend.models.ParkingSession;
import vn.parkngo.cloud.backend.models.QParkingSession;
import vn.parkngo.cloud.backend.models.UpdateParkingSession;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingSessionRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationParkingSessionController {
    @Autowired
    private SimpleParkingSessionRepository simpleParkingSessionRepository;
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @GetMapping("/{parkingStationId}/parking-sessions")
    public ResponseEntity<BaseResponse<List<ParkingSession>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateParkingSession.parkingStationId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateParkingSession.parkingStationId).is(parkingStationObjectId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<ParkingSession> parkingSessions = mongoTemplate.find(query, ParkingSession.class);
        return ResponseEntity.ok(BaseResponse.success(parkingSessions));
    }

    @GetMapping("/{parkingStationId}/parking-sessions/{parkingSessionId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingSessionObjectId = ObjectIdUtils.force(parkingSessionId);

        QParkingSession q = QParkingSession.parkingSession;
        ParkingSession parkingSession = simpleParkingSessionRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingSessionObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingSessionId)));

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

    @GetMapping("/{parkingStationId}/parking-sessions/{parkingSessionId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingSessionObjectId = ObjectIdUtils.force(parkingSessionId);

        QParkingSession q = QParkingSession.parkingSession;
        ParkingSession parkingSession = simpleParkingSessionRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingSessionObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingSessionId)));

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

    @GetMapping("/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingSessionObjectId = ObjectIdUtils.force(parkingSessionId);

        QParkingSession q = QParkingSession.parkingSession;
        ParkingSession parkingSession = simpleParkingSessionRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingSessionObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingSessionId)));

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

    @GetMapping("/{parkingStationId}/parking-sessions/{parkingSessionId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingSessionId") String parkingSessionId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId parkingSessionObjectId = ObjectIdUtils.force(parkingSessionId);

        QParkingSession q = QParkingSession.parkingSession;
        ParkingSession parkingSession = simpleParkingSessionRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(parkingSessionObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).parkingHistories(parkingSessionId)));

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
