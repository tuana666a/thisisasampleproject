package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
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
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.EndUserSimpleAd;
import vn.parkngo.cloud.backend.models.QEndUserSimpleAd;
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.models.UEndUserSimpleAd;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserSimpleAdRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/end-users")
@Validated
public class EndUserSimpleAdController {
    private @Autowired SimpleEndUserSimpleAdRepository simpleEndUserSimpleAdRepository;
    private @Autowired SimpleSimpleAdRepository simpleSimpleAdRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;
    private @Autowired GridFsTemplate gridFsTemplate;

    public EndUserSimpleAdController() {
    }

    @GetMapping("/current/simple-ads")
    public ResponseEntity<BaseResponse<List<SimpleAd>>> getCurrentSimpleAds(
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        List<ObjectId> simpleAdObjectIds = new QueryExecutor<>(EndUserSimpleAd.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UEndUserSimpleAd.endUserAccountId)
                        .and(CriteriaBuilder.from(UEndUserSimpleAd.endUserAccountId, "==", accountObjectId))
                        .sorts(sorts)
                        .page(page)
                        .size(size))
                .find()
                .stream()
                .map(x -> x.getSimpleAdId())
                .collect(Collectors.toList());
        List<SimpleAd> simpleAds = new LinkedList<>();
        simpleSimpleAdRepository.findAllById(simpleAdObjectIds).forEach(x -> simpleAds.add(x));
        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }

    @GetMapping("/current/simple-ads/{simpleAdId}/icon/file")
    public ResponseEntity<Resource> getIcon(
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);

        QEndUserSimpleAd qhas = QEndUserSimpleAd.endUserSimpleAd;
        simpleEndUserSimpleAdRepository.findOne(qhas.simpleAdId.eq(simpleAdObjectId).and(qhas.endUserAccountId.eq(accountObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId).simpleAds(simpleAdId)));
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findById(simpleAdObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().simpleAds(simpleAdId)));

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
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        String accountId = SecurityContextUtils.getAuthentication().getAccountId();
        ObjectId accountObjectId = ObjectIdUtils.force(accountId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);

        QEndUserSimpleAd qhas = QEndUserSimpleAd.endUserSimpleAd;
        simpleEndUserSimpleAdRepository.findOne(qhas.simpleAdId.eq(simpleAdObjectId).and(qhas.endUserAccountId.eq(accountObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().endUsers(accountId).simpleAds(simpleAdId)));
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findById(simpleAdObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().simpleAds(simpleAdId)));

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
