package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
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
import vn.parkngo.cloud.backend.models.QSimpleAd;
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.models.USimpleAd;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;
import vn.parkngo.cloud.backend.utils.CCriteria;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterSimpleAdController {
    @Autowired
    private SimpleSimpleAdRepository simpleSimpleAdRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @PostMapping("/{headquarterId}/simple-ads")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateSimpleAdRequest> bodies
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<SimpleAd> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = new LinkedList<>();
        for (CreateSimpleAdRequest body : bodies.getData()) {
            SimpleAd ad = new SimpleAd();
            ad.setTitle(body.getTitle());
            ad.setContent(body.getContent());
            ad.setHeadquarterId(headquarterObjectId);
            ad.setLink(body.getLink());
            ad.setLinks(body.getLinks());
            ad.setPreviewImageFileId(ObjectIdUtils.force(body.getPreviewImageFileId()));
            ad.setIconFileId(ObjectIdUtils.force(body.getIconFileId()));
            ad.setCreatedAt(System.currentTimeMillis());
            ad.setUpdatedAt(System.currentTimeMillis());
            ad.setStartAt(body.getStartAt());
            ad.setEndAt(body.getEndAt());
            ad.setPlacement(body.getPlacement());
            ad.setTargetEndUser(body.getTargetEndUser());
            toBeInserted.add(ad);
            responses.add(BaseResponse.success());
        }
        List<SimpleAd> saveds = simpleSimpleAdRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/{headquarterId}/simple-ad")
    public ResponseEntity<BaseResponse<SimpleAd>> createOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateSimpleAdRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        SimpleAd ad = new SimpleAd();
        ad.setTitle(body.getTitle());
        ad.setContent(body.getContent());
        ad.setHeadquarterId(headquarterObjectId);
        ad.setLink(body.getLink());
        ad.setLinks(body.getLinks());
        ad.setPreviewImageFileId(ObjectIdUtils.force(body.getPreviewImageFileId()));
        ad.setIconFileId(ObjectIdUtils.force(body.getIconFileId()));
        ad.setCreatedAt(System.currentTimeMillis());
        ad.setUpdatedAt(System.currentTimeMillis());
        ad.setStartAt(body.getStartAt());
        ad.setEndAt(body.getEndAt());
        ad.setPlacement(body.getPlacement());
        ad.setTargetEndUser(body.getTargetEndUser());
        SimpleAd saved = simpleSimpleAdRepository.save(ad);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @GetMapping("/{headquarterId}/simple-ads")
    public ResponseEntity<BaseResponse<List<SimpleAd>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<SimpleAd> simpleAds = new QueryExecutor<>(SimpleAd.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(USimpleAd.headquarterId)
                        .and(CriteriaBuilder.from(USimpleAd.headquarterId, "==", headquarterObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }

    @GetMapping("/{headquarterId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> getById(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);
        QSimpleAd q = QSimpleAd.simpleAd;
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findOne(q.headquarterId.eq(headquarterObjectId).and(q.id.eq(simpleAdObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).simpleAds(simpleAdId)));
        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }

    @PutMapping("/{headquarterId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody UpdateSimpleAdRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);

        Update update = new Update();
        if (body.getTitle() != null) update.set(USimpleAd.title, body.getTitle());
        if (body.getContent() != null) update.set(USimpleAd.content, body.getContent());
        if (body.getLink() != null) update.set(USimpleAd.link, body.getLink());
        if (body.getLinks() != null) update.set(USimpleAd.links, body.getLinks());
        if (body.getPreviewImageFileId() != null) update.set(USimpleAd.previewImageFileId, ObjectIdUtils.force(body.getPreviewImageFileId()));
        if (body.getIconFileId() != null) update.set(USimpleAd.iconFileId, ObjectIdUtils.force(body.getIconFileId()));
        if (body.getStartAt() != null) update.set(USimpleAd.startAt, body.getStartAt());
        if (body.getEndAt() != null) update.set(USimpleAd.endAt, body.getEndAt());
        if (body.getPlacement() != null) update.set(USimpleAd.placement, body.getPlacement());
        if (body.getTargetEndUser() != null) update.set(USimpleAd.targetEndUser, body.getTargetEndUser());

        update.set(USimpleAd.updatedAt, System.currentTimeMillis());
        Query q = new Query(CCriteria.idIs(simpleAdObjectId).and(USimpleAd.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, SimpleAd.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).simpleAds(simpleAdId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/simple-ads/{simpleAdId}/target-end-user")
    public ResponseEntity<BaseResponse<Long>> updateTargetEndUser(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody TargetEndUserRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);

        Update update = new Update();
        update.set(USimpleAd.targetEndUser, body.getTargetEndUser());
        update.set(USimpleAd.updatedAt, System.currentTimeMillis());

        Query q = new Query(CCriteria.idIs(simpleAdObjectId).and(USimpleAd.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, SimpleAd.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).simpleAds(simpleAdId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/{headquarterId}/simple-ads/{simpleAdId}/preview-image/file")
    public ResponseEntity<Resource> getPreviewImage(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findOne(QSimpleAd.simpleAd.headquarterId.eq(headquarterObjectId)
                        .and(QSimpleAd.simpleAd.id.eq(simpleAdObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).simpleAds(simpleAdId)));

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

    @GetMapping("/{headquarterId}/simple-ads/{simpleAdId}/icon/file")
    public ResponseEntity<Resource> getIcon(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findOne(QSimpleAd.simpleAd.headquarterId.eq(headquarterObjectId)
                        .and(QSimpleAd.simpleAd.id.eq(simpleAdObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).simpleAds(simpleAdId)));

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

    @DeleteMapping("/{headquarterId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> deleteOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);
        QSimpleAd q = QSimpleAd.simpleAd;
        SimpleAd simpleAd = simpleSimpleAdRepository
                .findOne(q.id.eq(simpleAdObjectId).and(q.headquarterId.eq(headquarterObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).simpleAds(simpleAdId)));
        simpleSimpleAdRepository.delete(simpleAd);
        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }
}
