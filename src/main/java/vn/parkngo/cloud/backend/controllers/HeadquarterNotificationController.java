package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.UpdateResult;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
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
import vn.parkngo.cloud.backend.models.UNotification;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleNotificationRepository;
import vn.parkngo.cloud.backend.utils.CCriteria;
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
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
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
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);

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
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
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
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        List<Notification> notifications = new QueryExecutor<>(Notification.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey(UNotification.headquarterId)
                        .and(CriteriaBuilder.from(UNotification.headquarterId, "==", headquarterObjectId))
                        .sorts(sorts)
                        .page(page).size(size))
                .find();
        return ResponseEntity.ok(BaseResponse.success(notifications));
    }

    @PutMapping("/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("notificationId") String notificationId,
            @Valid @RequestBody UpdateNotificationRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.force(notificationId);

        Update update = new Update();
        if (body.getTitle() != null) update.set(UNotification.title, body.getTitle());
        if (body.getBody() != null) update.set(UNotification.body, body.getBody());
        if (body.getData() != null) update.set(UNotification.data, body.getData());
        if (body.getNotifyAt() != null) update.set(UNotification.notifyAt, body.getNotifyAt());
        if (body.getImage() != null) update.set(UNotification.image, body.getImage());
        if (body.getTargetEndUser() != null) update.set(UNotification.targetEndUser, body.getTargetEndUser());

        Query q = new Query(CCriteria.idIs(notificationObjectId).and(UNotification.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, update, Notification.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).notifications(notificationId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/{headquarterId}/notifications/{notificationId}/target-end-user")
    public ResponseEntity<BaseResponse<Long>> updateTargetEndUser(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("notificationId") String notificationId,
            @Valid @RequestBody TargetEndUserRequest body
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.force(notificationId);
        Query q = new Query(CCriteria.idIs(notificationObjectId).and(UNotification.headquarterId).is(headquarterObjectId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, Update.update(UNotification.targetEndUser, body.getTargetEndUser()), Notification.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.create().headquarters(headquarterId).notifications(notificationId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Notification>> getById(
            @NotNullObjectId @PathVariable("headquarterId") String headquarterId,
            @NotNullObjectId @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.force(notificationId);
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
        ObjectId headquarterObjectId = ObjectIdUtils.force(headquarterId);
        ObjectId notificationObjectId = ObjectIdUtils.force(notificationId);
        QNotification q = QNotification.notification;
        Notification notification = simpleNotificationRepository
                .findOne(q.id.eq(notificationObjectId).and(q.headquarterId.eq(headquarterObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().headquarters(headquarterId).notifications(notificationId)));
        simpleNotificationRepository.delete(notification);
        return ResponseEntity.ok(BaseResponse.success(notification));
    }
}
