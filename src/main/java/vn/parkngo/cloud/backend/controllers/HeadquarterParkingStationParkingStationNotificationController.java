package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Config;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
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
import vn.parkngo.cloud.backend.services.QueryExecutor;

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
        List<ParkingStationNotification> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
                    throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
                }
                ParkingStationNotification notification = new ParkingStationNotification();
                notification.setTitle(body.getTitle());
                notification.setBody(body.getBody());
                notification.setHeadquarterId(headquarterId);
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
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<ParkingStationNotification> notifications = new QueryExecutor<>(mongoTemplate, ParkingStationNotification.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(UpdateParkingStationNotification.headquarterId)
                .addDropKey(UpdateParkingStationNotification.parkingStationId)
                .addCriteriaPartLater(UpdateParkingStationNotification.headquarterId, Config.EQ, headquarterId)
                .addCriteriaPartLater(UpdateParkingStationNotification.parkingStationId, Config.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(notifications));
    }

    @DeleteMapping("/{headquarterId}/parking-stations/{parkingStationId}/parking-station-notifications/{notificationId}")
    public ResponseEntity<BaseResponse<ParkingStationNotification>> deleteById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        if (!headquarterService.existsById(headquarterId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId));
        }

        if (!simpleParkingStationRepository.existsByIdAndHeadquarterId(parkingStationId, headquarterId)) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId));
        }

        ParkingStationNotification notification = simpleParkingStationNotificationRepository
                .findOne(QParkingStationNotification.parkingStationNotification.headquarterId.eq(headquarterId)
                        .and(QParkingStationNotification.parkingStationNotification.parkingStationId.eq(parkingStationId))
                        .and(QParkingStationNotification.parkingStationNotification.id.eq(notificationId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).parkingStations(parkingStationId).notifications(notificationId)));

        simpleParkingStationNotificationRepository.deleteById(notification.getId());

        return ResponseEntity.ok(BaseResponse.success(notification));
    }
}
