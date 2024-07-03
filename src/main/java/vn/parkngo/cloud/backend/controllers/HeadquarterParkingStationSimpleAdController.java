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
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.FileIdIsNullException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KSimpleAd;
import vn.parkngo.cloud.backend.models.SimpleAd;
import vn.parkngo.cloud.backend.models.UpdateSimpleAd;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateSimpleAdRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateSimpleAdRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationSimpleAdController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;
    private @Autowired GridFsTemplate gridFsTemplate;
    private @Autowired SimpleGridFsService simpleGridFsService;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<Long>> updateAdById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId,
            @Valid @RequestBody UpdateSimpleAdRequest body
    ) throws SafeException {
        Update update = UpdateSimpleAd.builder()
                .titleIfNotNull(body.getTitle())
                .contentIfNotNull(body.getContent())
                .linkIfNotNull(body.getLink())
                .linksIfNotNull(body.getLinks())
                .previewImageFileIdIfNotNull(ObjectIdUtils.force(body.getPreviewImageFileId()))
                .iconFileIdIfNotNull(ObjectIdUtils.force(body.getIconFileId()))
                .startAtIfNotNull(body.getStartAt())
                .endAtIfNotNull(body.getEndAt())
                .placementIfNotNull(body.getPlacement())
                .targetEndUserIfNotNull(body.getTargetEndUser())
                .updatedAt(System.currentTimeMillis())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KSimpleAd.id).is(simpleAdId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.headquarterId).is(headquarterId)
        ), update, SimpleAd.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));
        }

        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}")
    public ResponseEntity<BaseResponse<SimpleAd>> deleteAdById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));

        mongoTemplate.remove(simpleAd);

        return ResponseEntity.ok(BaseResponse.success(simpleAd));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}/preview-image/file")
    public ResponseEntity<Resource> getAdPreviewImage(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));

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

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads/{simpleAdId}/icon/file")
    public ResponseEntity<Resource> getAdIcon(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("simpleAdId") String simpleAdId
    ) throws SafeException {
        SimpleAd simpleAd = mongoTemplate.findOne(new Query(
                Criteria.where(KSimpleAd.headquarterId).is(headquarterId)
                        .and(KSimpleAd.parkingStationId).is(parkingStationId)
                        .and(KSimpleAd.id).is(simpleAdId)
        ), SimpleAd.class);
        if (isNull(simpleAd)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId).simpleAds(simpleAdId));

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

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManySimpleAds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateSimpleAdRequest> bodies
    ) throws SafeException {
        List<SimpleAd> simpleAds = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
                    throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
                }

                SimpleAd ad = new SimpleAd();
                ad.setHeadquarterId(headquarterId);
                ad.setParkingStationId(parkingStationId);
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
                simpleAds.add(ad);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(simpleAds);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/simple-ads")
    public ResponseEntity<BaseResponse<List<SimpleAd>>> findSimpleAds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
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
                .addDropKey(KSimpleAd.parkingStationId)
                .addCriteriaPart(KSimpleAd.headquarterId, Operator.EQ, headquarterId)
                .addCriteriaPart(KSimpleAd.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(simpleAds));
    }
}
