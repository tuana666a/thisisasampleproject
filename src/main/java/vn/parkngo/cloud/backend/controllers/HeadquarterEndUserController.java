package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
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
import vn.parkngo.cloud.backend.constants.CommonKey;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;
import vn.parkngo.cloud.backend.models.KEndUserAccount;
import vn.parkngo.cloud.backend.models.UpdateEndUserAccount;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.UpdateEndUserLevelRequest;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import java.util.List;

import static java.util.Objects.isNull;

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
    private @Autowired AuthService authService;

    @GetMapping("/{headquarterId}/end-users")
    public ResponseEntity<BaseResponse<List<EndUserAccount>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<EndUserAccount> accounts = new QueryExecutor<>(mongoTemplate, EndUserAccount.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KEndUserAccount.headquarterId)
                .addCriteriaPart(KEndUserAccount.headquarterId, Operator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(accounts));
    }

    @GetMapping("/{headquarterId}/end-users/{endUserId}/citizen-id-card-1/file")
    public ResponseEntity<Resource> getCitizenIdCard1_V2(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("endUserId") String endUserId
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));
        EndUserAccount account = mongoTemplate.findOne(new Query(Criteria.where(KEndUserAccount.id).is(endUserId)
                .and(KEndUserAccount.headquarterId).is(headquarterId)), EndUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarters(headquarterId).endUsers(endUserId));
        ObjectId fileId = account.getCitizenIdCardFileId1();

        if (fileId == null) {
            throw new FileIdIsNullException();
        }

        GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where(CommonKey._id).is(fileId)));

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
        authService.hasRoleLvGteActionLv("Get", NS.builder().headquarters(headquarterId));
        EndUserAccount account = mongoTemplate.findOne(new Query(Criteria.where(KEndUserAccount.id).is(endUserId)
                .and(KEndUserAccount.headquarterId).is(headquarterId)), EndUserAccount.class);
        if (isNull(account)) throw new NotFoundException(NS.builder().headquarters(headquarterId).endUsers(endUserId));
        ObjectId fileId = account.getCitizenIdCardFileId2();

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
        authService.hasRoleLvGteActionLv("Put", NS.builder().headquarters(headquarterId));
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KEndUserAccount.id).is(endUserId).and(KEndUserAccount.headquarterId).is(headquarterId)
        ), UpdateEndUserAccount.builder().level(body.getLevel()).build(), EndUserAccount.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).endUsers(endUserId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }
}
