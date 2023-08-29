package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.QNotification;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleNotificationRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/headquarters")
@Validated
public class HeadquarterNotificationController {
    @Autowired
    private SimpleNotificationRepository simpleNotificationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostMapping("/{headquarterId}/notifications")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateNotificationRequest> bodies
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        List<Notification> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            Notification notification = new Notification();
            notification.setTitle(body.getTitle());
            notification.setBody(body.getBody());
            notification.setHeadquarterId(headquarterObjectId);
            notification.setData(body.getData());
            notification.setCreatedAt(System.currentTimeMillis());
            notification.setNotifyAt(body.getNotifyAt());
            notification.setImage(body.getImage());
            notification.setTargetEndUser(body.getTargetEndUser());
            toBeInserted.add(notification);
            return BaseResponse.success();
        }).collect(Collectors.toList());
        simpleNotificationRepository.saveAll(toBeInserted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/{headquarterId}/immediate-notifications")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyImmediate(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateNotificationRequest> bodies
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);

        List<Notification> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            Notification notification = new Notification();
            notification.setTitle(body.getTitle());
            notification.setBody(body.getBody());
            notification.setHeadquarterId(headquarterObjectId);
            notification.setData(body.getData());
            notification.setCreatedAt(System.currentTimeMillis());
            notification.setNotifyAt(System.currentTimeMillis());
            notification.setImage(body.getImage());
            notification.setTargetEndUser(body.getTargetEndUser());
            notification.setSent(true);
            toBeInserted.add(notification);
            return BaseResponse.success();
        }).collect(Collectors.toList());

        Iterable<Notification> saved = simpleNotificationRepository.saveAll(toBeInserted);

        for (Notification n : saved) {
            rabbitTemplate.convertAndSend(QueueName.SEND_ONE_NOTIFICATION, n);
        }

        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PostMapping("/{headquarterId}/notification")
    public ResponseEntity<BaseResponse<Notification>> createOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateNotificationRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        Notification notification = new Notification();
        notification.setTitle(body.getTitle());
        notification.setBody(body.getBody());
        notification.setHeadquarterId(headquarterObjectId);
        notification.setData(body.getData());
        notification.setCreatedAt(System.currentTimeMillis());
        notification.setNotifyAt(body.getNotifyAt());
        notification.setImage(body.getImage());
        notification.setTargetEndUser(body.getTargetEndUser());
        Notification saved = simpleNotificationRepository.save(notification);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @GetMapping("/{headquarterId}/notifications")
    public ResponseEntity<BaseResponse<List<Notification>>> find(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException, QueryResolverException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        List<Notification> notifications = new QueryExecutor<>(Notification.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey("headquarterId")
                        .and(CriteriaBuilder.from("headquarterId", "==", headquarterObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(notifications));
    }

    @PutMapping("/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Notification>> updateOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("notificationId") String notificationId,
            @Valid @RequestBody UpdateNotificationRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.requireObjectId(notificationId);

        Notification notification = simpleNotificationRepository
                .findOne(QNotification.notification.headquarterId.eq(headquarterObjectId)
                        .and(QNotification.notification.id.eq(notificationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).notifications(notificationId)));

        notification.setTitle(body.getTitle());
        notification.setBody(body.getBody());
        notification.setHeadquarterId(headquarterObjectId);
        notification.setData(body.getData());
        notification.setNotifyAt(body.getNotifyAt());
        notification.setImage(body.getImage());
        notification.setTargetEndUser(body.getTargetEndUser());

        simpleNotificationRepository.save(notification);
        return ResponseEntity.ok(BaseResponse.success(notification));
    }

    @PutMapping("/{headquarterId}/notifications/{notificationId}/target-end-user")
    public ResponseEntity<BaseResponse<Notification>> updateTargetEndUser(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("notificationId") String notificationId,
            @Valid @RequestBody TargetEndUserRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.requireObjectId(notificationId);
        QNotification q = QNotification.notification;
        Notification notification = simpleNotificationRepository
                .findOne(q.headquarterId.eq(headquarterObjectId).and(q.id.eq(notificationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).notifications(notificationId)));
        notification.setTargetEndUser(body.getTargetEndUser());
        return ResponseEntity.ok(BaseResponse.success(notification));
    }

    @GetMapping("/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Notification>> getById(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.requireObjectId(notificationId);
        QNotification q = QNotification.notification;
        Notification notification = simpleNotificationRepository
                .findOne(q.headquarterId.eq(headquarterObjectId).and(q.id.eq(notificationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).notifications(notificationId)));
        return ResponseEntity.ok(BaseResponse.success(notification));
    }

    @DeleteMapping("/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Notification>> deleteOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.requireObjectId(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.requireObjectId(notificationId);
        QNotification q = QNotification.notification;
        Notification notification = simpleNotificationRepository
                .findOne(q.id.eq(notificationObjectId).and(q.headquarterId.eq(headquarterObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).notifications(notificationId)));
        simpleNotificationRepository.delete(notification);
        return ResponseEntity.ok(BaseResponse.success(notification));
    }
}
