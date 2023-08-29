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
import vn.parkngo.cloud.backend.models.QSimpleAd;
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateSimpleAdRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateSimpleAdRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleSimpleAdRepository;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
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
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateSimpleAdRequest> bodies
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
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
                ad.setPreviewImageFileId(ObjectIdUtils.requireObjectId(body.getPreviewImageFileId()));
                ad.setIconFileId(ObjectIdUtils.requireObjectId(body.getIconFileId()));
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
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        List<SimpleAd> simpleAds = new QueryExecutor<>(SimpleAd.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey("parkingStationId", "headquarterId")
                        .and(CriteriaBuilder.from("headquarterId", "==", headquarterObjectId))
                        .and(CriteriaBuilder.from("parkingStationId", "==", parkingStationObjectId))
                        .page(page).size(size)
                        .sorts(sorts))
                .find();

        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }

    @PutMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> update(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody UpdateSimpleAdRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.requireObjectId(simpleAdId);

        SimpleAd ad = simpleSimpleAdRepository.findOne(QSimpleAd.simpleAd.headquarterId.eq(headquarterObjectId)
                        .and(QSimpleAd.simpleAd.parkingStationId.eq(parkingStationObjectId))
                        .and(QSimpleAd.simpleAd.id.eq(simpleAdObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId)));

        ad.setTitle(body.getTitle());
        ad.setContent(body.getContent());
        ad.setLink(body.getLink());
        ad.setLinks(body.getLinks());
        ad.setPreviewImageFileId(ObjectIdUtils.requireObjectId(body.getPreviewImageFileId()));
        ad.setIconFileId(ObjectIdUtils.requireObjectId(body.getIconFileId()));
        ad.setCreatedAt(System.currentTimeMillis());
        ad.setUpdatedAt(System.currentTimeMillis());
        ad.setStartAt(body.getStartAt());
        ad.setEndAt(body.getEndAt());
        ad.setUpdatedAt(System.currentTimeMillis());
        ad.setPlacement(body.getPlacement());

        SimpleAd simpleAd = simpleSimpleAdRepository.save(ad);

        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }

    @DeleteMapping("/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.requireObjectId(simpleAdId);

        if (!headquarterService.existsById(headquarterObjectId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(ObjectIdUtils.requireObjectId(parkingStationId), ObjectIdUtils.requireObjectId(headquarterId))) {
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
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.requireObjectId(simpleAdId);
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
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId simpleAdObjectId = ObjectIdUtils.requireObjectId(simpleAdId);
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
