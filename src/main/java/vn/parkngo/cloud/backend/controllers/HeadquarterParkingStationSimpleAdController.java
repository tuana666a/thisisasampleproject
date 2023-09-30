package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
import ai.techpro.springframework.data.mongodb.query.builders.CriteriaBuilder;
import ai.techpro.springframework.data.mongodb.query.builders.QueryBuilder;
import ai.techpro.springframework.data.mongodb.query.QueryExecutor;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.QSimpleAd;
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.models.UpdateSimpleAd;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateSimpleAdRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateSimpleAdRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterParkingStationSimpleAdController {
    @Autowired
    private SimpleSimpleAdRepository simpleSimpleAdRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private HeadquarterService headquarterService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @PostMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateSimpleAdRequest> bodies
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<SimpleAd> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)) {
                    throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
                }

                SimpleAd ad = new SimpleAd();
                ad.setHeadquarterId(headquarterObjectId);
                ad.setParkingStationId(parkingStationObjectId);
                ad.setTitle(body.getTitle());
                ad.setContent(body.getContent());
                ad.setLink(body.getLink());
                ad.setLinks(body.getLinks());
                ad.setPreviewImageFileId(ObjectIdUtils.force(body.getPreviewImageFileId()));
                ad.setIconFileId(ObjectIdUtils.force(body.getIconFileId()));
                ad.setCreatedAt(System.currentTimeMillis());
                ad.setUpdatedAt(System.currentTimeMillis());
                ad.setStartAt(body.getStartAt());
                ad.setEndAt(body.getEndAt());
                ad.setPlacement(body.getPlacement());
                toBeInserted.add(ad);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        List<SimpleAd> saved = simpleSimpleAdRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads")
    public ResponseEntity<BaseResponse<List<SimpleAd>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);

        List<SimpleAd> simpleAds = new QueryExecutor<>(SimpleAd.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UpdateSimpleAd.parkingStationId, UpdateSimpleAd.headquarterId)
                        .and(CriteriaBuilder.from(UpdateSimpleAd.headquarterId, "==", headquarterObjectId))
                        .and(CriteriaBuilder.from(UpdateSimpleAd.parkingStationId, "==", parkingStationObjectId))
                        .page(page).size(size)
                        .sorts(sorts))
                .find();

        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<Long>> update(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody UpdateSimpleAdRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);

        Update update = new Update();

        UpdateSimpleAd.titleIfNotNull(update, body.getTitle());
        UpdateSimpleAd.contentIfNotNull(update, body.getContent());
        UpdateSimpleAd.linkIfNotNull(update, body.getLink());
        UpdateSimpleAd.linksIfNotNull(update, body.getLinks());
        UpdateSimpleAd.previewImageFileIdIfNotNull(update, ObjectIdUtils.force(body.getPreviewImageFileId()));
        UpdateSimpleAd.iconFileIdIfNotNull(update, ObjectIdUtils.force(body.getIconFileId()));
        UpdateSimpleAd.startAtIfNotNull(update, body.getStartAt());
        UpdateSimpleAd.endAtIfNotNull(update, body.getEndAt());
        UpdateSimpleAd.placementIfNotNull(update, body.getPlacement());
        UpdateSimpleAd.targetEndUserIfNotNull(update, body.getTargetEndUser());

        UpdateSimpleAd.updatedAt(update, System.currentTimeMillis());
        Query q = new Query(C.id(simpleAdObjectId)
                .and(UpdateSimpleAd.parkingStationId).is(parkingStationObjectId)
                .and(UpdateSimpleAd.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, SimpleAd.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);

        if (!headquarterService.existsById(headquarterObjectId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(ObjectIdUtils.force(parkingStationId), ObjectIdUtils.force(headquarterId))) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        SimpleAd simpleAd = simpleSimpleAdRepository.findOne(QSimpleAd.simpleAd.headquarterId.eq(headquarterObjectId)
                        .and(QSimpleAd.simpleAd.parkingStationId.eq(parkingStationObjectId))
                        .and(QSimpleAd.simpleAd.id.eq(simpleAdObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId)));

        simpleSimpleAdRepository.deleteById(simpleAd.getId());

        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}/preview-image/file")
    public ResponseEntity<Resource> getPreviewImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);
        SimpleAd simpleAd = simpleSimpleAdRepository.findOne(QSimpleAd.simpleAd.headquarterId.eq(headquarterObjectId)
                        .and(QSimpleAd.simpleAd.parkingStationId.eq(parkingStationObjectId))
                        .and(QSimpleAd.simpleAd.id.eq(simpleAdObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId)));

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

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}/icon/file")
    public ResponseEntity<Resource> getIcon(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.force(simpleAdId);
        SimpleAd simpleAd = simpleSimpleAdRepository.findOne(QSimpleAd.simpleAd.headquarterId.eq(headquarterObjectId)
                        .and(QSimpleAd.simpleAd.parkingStationId.eq(parkingStationObjectId))
                        .and(QSimpleAd.simpleAd.id.eq(simpleAdObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId)));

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
}
