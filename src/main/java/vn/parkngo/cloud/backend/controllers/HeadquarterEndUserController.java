package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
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
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.UpdateEndUserAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateEndUserLevelRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import java.util.List;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterEndUserController {

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping("/{headquarterId}/end-users")
    public ResponseEntity<BaseResponse<List<EndUserAccount>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateEndUserAccount.headquarterId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateEndUserAccount.headquarterId).is(headquarterObjectId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<EndUserAccount> accounts = mongoTemplate.find(query, EndUserAccount.class);
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @GetMapping("/{headquarterId}/end-users/{endUserId}/citizen-id-card-1/file")
    public ResponseEntity<Resource> getCitizenIdCard1_V2(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("endUserId") String endUserId
    ) throws SafeException {
        ObjectId endUserAccountObjectId = ObjectIdUtils.force(endUserId);
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findByIdAndHeadquarterId(endUserAccountObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).endUsers(endUserId)));
        ObjectId fileId = endUserAccount.getCitizenIdCardFileId1();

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

    @GetMapping("/{headquarterId}/end-users/{endUserId}/citizen-id-card-2/file")
    public ResponseEntity<Resource> getCitizenIdCard2_V2(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("endUserId") String endUserId
    ) throws SafeException {
        ObjectId endUserAccountObjectId = ObjectIdUtils.force(endUserId);
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

        EndUserAccount endUserAccount = simpleEndUserAccountRepository.findByIdAndHeadquarterId(endUserAccountObjectId, headquarterObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).endUsers(endUserId)));
        ObjectId fileId = endUserAccount.getCitizenIdCardFileId2();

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

    @PutMapping("/{headquarterId}/end-users/{endUserId}/level")
    public ResponseEntity<BaseResponse<?>> setLevel(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("endUserId") String endUserId,
            @RequestBody UpdateEndUserLevelRequest body
    ) throws SafeException {
        ObjectId endUserAccountObjectId = ObjectIdUtils.force(endUserId);
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        Query q = new Query(C.id(endUserAccountObjectId).and(UpdateEndUserAccount.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateEndUserAccount.level(body.getLevel()), EndUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).endUsers(endUserId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }
}
