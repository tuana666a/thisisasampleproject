package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStationNotification;
import vn.parkngo.cloud.backend.models.QParkingStationNotification;
import vn.parkngo.cloud.backend.models.UpdateParkingStationNotification;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateNotificationRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationNotificationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.HeadquarterService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterParkingStationParkingStationNotificationController {
    @Autowired
    private SimpleParkingStationNotificationRepository simpleParkingStationNotificationRepository;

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

    @PostMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateNotificationRequest> bodies
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        List<ParkingStationNotification> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationObjectId, headquarterObjectId)) {
                    throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
                }

                ParkingStationNotification notification = new ParkingStationNotification();
                notification.setTitle(body.getTitle());
                notification.setBody(body.getBody());
                notification.setHeadquarterId(headquarterObjectId);
                notification.setData(body.getData());
                notification.setCreatedAt(System.currentTimeMillis());
                notification.setNotifyAt(body.getNotifyAt());
                notification.setImage(body.getImage());
                toBeInserted.add(notification);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());
        simpleParkingStationNotificationRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @GetMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications")
    public ResponseEntity<BaseResponse<List<ParkingStationNotification>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateParkingStationNotification.headquarterId, UpdateParkingStationNotification.parkingStationId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries)
                .and(UpdateParkingStationNotification.headquarterId).is(headquarterObjectId)
                .and(UpdateParkingStationNotification.parkingStationId).is(parkingStationObjectId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<ParkingStationNotification> notifications = mongoTemplate.find(query, ParkingStationNotification.class);
        return ResponseEntity.ok(BaseResponse.success(notifications));
    }

    @DeleteMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications/{notificationId}")
    public ResponseEntity<BaseResponse<ParkingStationNotification>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId notificationObjectId = ObjectIdUtils.force(notificationId);

        if (!headquarterService.existsById(headquarterObjectId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(ObjectIdUtils.force(parkingStationId), ObjectIdUtils.force(headquarterId))) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        ParkingStationNotification notification = simpleParkingStationNotificationRepository
                .findOne(QParkingStationNotification.parkingStationNotification.headquarterId.eq(headquarterObjectId)
                        .and(QParkingStationNotification.parkingStationNotification.parkingStationId.eq(parkingStationObjectId))
                        .and(QParkingStationNotification.parkingStationNotification.id.eq(notificationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId).notifications(notificationId)));

        simpleParkingStationNotificationRepository.deleteById(notification.getId());

        return ResponseEntity.ok(BaseResponse.success(notification));
    }
}
