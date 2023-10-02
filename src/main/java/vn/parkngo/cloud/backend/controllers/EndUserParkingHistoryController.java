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
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.QParkingHistory;
import vn.parkngo.cloud.backend.models.UpdateParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingHistoryRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import java.util.List;

@RestController
@RequestMapping("/api/end-users")
public class EndUserParkingHistoryController {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleParkingHistoryRepository simpleParkingHistoryRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @GetMapping("/current/parking-histories")
    public ResponseEntity<BaseResponse<List<ParkingHistory>>> find(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "createdAt=-1") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findById(accountObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId)));

        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateParkingHistory.customerPhoneNumber);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateParkingHistory.customerPhoneNumber).is(endUserAccount.getPhoneNumber());
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<ParkingHistory> parkingHistories = mongoTemplate.find(query, ParkingHistory.class);

        return ResponseEntity.ok(BaseResponse.success(parkingHistories));
    }

    @GetMapping("/current/parking-histories/{parkingHistoryId}/image-in/file")
    public ResponseEntity<Resource> getImageInFile(
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingHistoryObjectId = ObjectIdUtils.force(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryObjectId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingHistories(parkingHistoryId)));

        ObjectId fileId = parkingHistory.getImageInFileId();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = simpleGridFsService.findById(fileId);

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

    @GetMapping("/current/parking-histories/{parkingHistoryId}/image-out/file")
    public ResponseEntity<Resource> getImageOutFile(
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingHistoryObjectId = ObjectIdUtils.force(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryObjectId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingHistories(parkingHistoryId)));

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

    @GetMapping("/current/parking-histories/{parkingHistoryId}/overview-image-in/file")
    public ResponseEntity<Resource> getOverviewImageInFile(
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingHistoryObjectId = ObjectIdUtils.force(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryObjectId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingHistories(parkingHistoryId)));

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

    @GetMapping("/current/parking-histories/{parkingHistoryId}/overview-image-out/file")
    public ResponseEntity<Resource> getOverviewImageOutFile(
            @PathVariable("parkingHistoryId") String parkingHistoryId
    ) throws SafeException {
        ObjectId parkingHistoryObjectId = ObjectIdUtils.force(parkingHistoryId);

        QParkingHistory q = QParkingHistory.parkingHistory;
        ParkingHistory parkingHistory = simpleParkingHistoryRepository
                .findOne(q.id.eq(parkingHistoryObjectId))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingHistories(parkingHistoryId)));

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
