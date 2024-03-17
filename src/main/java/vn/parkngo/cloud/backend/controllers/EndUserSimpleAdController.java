package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import vn.parkngo.cloud.backend.models.EndUserSimpleAd;
import vn.parkngo.cloud.backend.models.KEndUserSimpleAd;
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.models.KEndUserSimpleAd;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserSimpleAdRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.Q;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserSimpleAdController {
    private @Autowired SimpleEndUserSimpleAdRepository simpleEndUserSimpleAdRepository;
    private @Autowired SimpleSimpleAdRepository simpleSimpleAdRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired GridFsTemplate gridFsTemplate;

    @GetMapping("/current/simple-ads")
    public ResponseEntity<BaseResponse<List<SimpleAd>>> getCurrentSimpleAds(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;
        List<Object> simpleAdObjectIds = new QueryExecutor<>(mongoTemplate, EndUserSimpleAd.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KEndUserSimpleAd.endUserAccountId)
                .addCriteriaPart(KEndUserSimpleAd.endUserAccountId, Operator.EQ, accountId)
                .find()
                .stream()
                .map(EndUserSimpleAd::getSimpleAdId)
                .collect(Collectors.toList());
        List<SimpleAd> simpleAds = mongoTemplate.find(Q.id.in(simpleAdObjectIds), SimpleAd.class);
        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }

    @GetMapping("/current/simple-ads/{simpleAdId}/icon/file")
    public ResponseEntity<Resource> getIcon(
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        EndUserSimpleAd endUserSimpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KEndUserSimpleAd.simpleAdId).is(simpleAdId).and(KEndUserSimpleAd.endUserAccountId).is(accountId)
        ), EndUserSimpleAd.class);
        if (isNull(endUserSimpleAd)) throw new NotFoundException(NS.builder().endUsers(accountId).simpleAds(simpleAdId));
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findById(simpleAdId)
                .orElseThrow(() -> new NotFoundException(NS.builder().simpleAds(simpleAdId)));

        ObjectId fileId = simpleAd.getIconFileId();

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

    @GetMapping("/current/simple-ads/{simpleAdId}/preview-image/file")
    public ResponseEntity<Resource> getPreviewImage(
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        String accountId = AuthService.getCurrentPrincipal().getAccountId();
        EndUserSimpleAd endUserSimpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KEndUserSimpleAd.simpleAdId).is(simpleAdId).and(KEndUserSimpleAd.endUserAccountId).is(accountId)
        ), EndUserSimpleAd.class);
        if (isNull(endUserSimpleAd)) throw new NotFoundException(NS.builder().endUsers(accountId).simpleAds(simpleAdId));
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findById(simpleAdId)
                .orElseThrow(() -> new NotFoundException(NS.builder().simpleAds(simpleAdId)));

        ObjectId fileId = simpleAd.getPreviewImageFileId();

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
