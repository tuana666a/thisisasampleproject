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
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.CommonKey;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KSimpleAd;
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.models.UpdateSimpleAd;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterSimpleAdController {
    @Autowired
    private SimpleSimpleAdRepository simpleSimpleAdRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @PostMapping("/headquarters/{headquarterId}/simple-ads")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateSimpleAdRequest> bodies
    ) throws SafeException {
        List<SimpleAd> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = new LinkedList<>();
        for (CreateSimpleAdRequest body : bodies.getData()) {
            SimpleAd ad = new SimpleAd();
            ad.setTitle(body.getTitle());
            ad.setContent(body.getContent());
            ad.setHeadquarterId(headquarterId);
            ad.setLink(body.getLink());
            ad.setLinks(body.getLinks());
            ad.setPreviewImageFileId(ObjectIdUtils.optional(body.getPreviewImageFileId()));
            ad.setIconFileId(ObjectIdUtils.optional(body.getIconFileId()));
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

    @PostMapping("/headquarters/{headquarterId}/simple-ad")
    public ResponseEntity<BaseResponse<SimpleAd>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateSimpleAdRequest body
    ) throws SafeException {
        SimpleAd ad = new SimpleAd();
        ad.setTitle(body.getTitle());
        ad.setContent(body.getContent());
        ad.setHeadquarterId(headquarterId);
        ad.setLink(body.getLink());
        ad.setLinks(body.getLinks());
        ad.setPreviewImageFileId(ObjectIdUtils.optional(body.getPreviewImageFileId()));
        ad.setIconFileId(ObjectIdUtils.optional(body.getIconFileId()));
        ad.setCreatedAt(System.currentTimeMillis());
        ad.setUpdatedAt(System.currentTimeMillis());
        ad.setStartAt(body.getStartAt());
        ad.setEndAt(body.getEndAt());
        ad.setPlacement(body.getPlacement());
        ad.setTargetEndUser(body.getTargetEndUser());
        SimpleAd saved = simpleSimpleAdRepository.save(ad);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @GetMapping("/headquarters/{headquarterId}/simple-ads")
    public ResponseEntity<BaseResponse<List<SimpleAd>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<SimpleAd> simpleAds = new QueryExecutor<>(mongoTemplate, SimpleAd.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KSimpleAd.headquarterId)
                .addCriteriaPart(KSimpleAd.headquarterId, Operator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }

    @GetMapping("/headquarters/{headquarterId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> getById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId).and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).simpleAds(simpleAdId));
        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }

    @PutMapping("/headquarters/{headquarterId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody UpdateSimpleAdRequest body
    ) throws SafeException {
        Update update = UpdateSimpleAd.builder()
                .titleIfNotNull(body.getTitle())
                .contentIfNotNull(body.getContent())
                .linkIfNotNull(body.getLink())
                .linksIfNotNull(body.getLinks())
                .previewImageFileIdIfNotNull(ObjectIdUtils.optional(body.getPreviewImageFileId()))
                .iconFileIdIfNotNull(ObjectIdUtils.optional(body.getIconFileId()))
                .startAtIfNotNull(body.getStartAt())
                .endAtIfNotNull(body.getEndAt())
                .placementIfNotNull(body.getPlacement())
                .targetEndUserIfNotNull(body.getTargetEndUser())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KSimpleAd.id).is(simpleAdId).and(KSimpleAd.headquarterId).is(headquarterId)
        ), update, SimpleAd.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).simpleAds(simpleAdId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/simple-ads/{simpleAdId}/target-end-user")
    public ResponseEntity<BaseResponse<Long>> updateTargetEndUser(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody TargetEndUserRequest body
    ) throws SafeException {
        Update update = UpdateSimpleAd.builder()
                .targetEndUser(body.getTargetEndUser())
                .updatedAt(System.currentTimeMillis())
                .build();

        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KSimpleAd.id).is(simpleAdId).and(KSimpleAd.headquarterId).is(headquarterId)
        ), update, SimpleAd.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).simpleAds(simpleAdId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/headquarters/{headquarterId}/simple-ads/{simpleAdId}/preview-image/file")
    public ResponseEntity<Resource> getPreviewImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId).and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).simpleAds(simpleAdId));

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

    @GetMapping("/headquarters/{headquarterId}/simple-ads/{simpleAdId}/icon/file")
    public ResponseEntity<Resource> getIcon(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId).and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).simpleAds(simpleAdId));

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

    @DeleteMapping("/headquarters/{headquarterId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> deleteOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId).and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).simpleAds(simpleAdId));
        simpleSimpleAdRepository.delete(simpleAd);
        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }

    @PostMapping("/headquarters/{headquarterId}/simple-ads/media")
    public ResponseEntity<BaseResponse<String>> uploadOne(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam("file") MultipartFile file
    ) throws NoFileUploadException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        String filename = UUID.randomUUID().toString();
        Document metadata = new Document();
        metadata.append("contentType", file.getContentType());
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        return ResponseEntity.ok(BaseResponse.success(fileId.toString()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/simple-ads/medias/{fileId}")
    public ResponseEntity<BaseResponse<String>> deleteOne(
            @PathVariable("fileId") String fileId
    ) throws SafeException {
        // TODO: check privilege
        ObjectId fileObjectId = ObjectIdUtils.force(fileId);
        gridFsTemplate.delete(new Query(Criteria.where(CommonKey._id).is(fileObjectId)));
        return ResponseEntity.ok(BaseResponse.success(fileObjectId.toString()));
    }

    @GetMapping("/headquarters/{headquarterId}/simple-ads/medias/{fileId}")
    public ResponseEntity<Resource> getById(
            @PathVariable("fileId") String fileId
    ) throws SafeException {
        // TODO: check privilege
        ObjectId fileObjectId = ObjectIdUtils.force(fileId);

        GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where(CommonKey._id).is(fileObjectId)));

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        GridFsResource resource = gridFsTemplate.getResource(file);
        Document metadata = file.getMetadata();
        return ResponseEntity.ok()
                .contentLength(file.getLength())
                .contentType(MediaType.valueOf(metadata == null ? "text/plain" : metadata.getString("contentType")))
                .body(resource);
    }
}
