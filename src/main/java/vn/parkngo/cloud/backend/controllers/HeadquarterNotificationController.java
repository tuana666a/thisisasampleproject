package vn.parkngo.cloud.backend.controllers;

import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KNotification;
import vn.parkngo.cloud.backend.models.Notification;
import vn.parkngo.cloud.backend.models.UpdateNotification;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.repositories.SimpleNotificationRepository;
import vn.parkngo.cloud.backend.services.QueryExecutor;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterNotificationController {
    @Autowired
    private SimpleNotificationRepository simpleNotificationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostMapping("/headquarters/{headquarterId}/notifications")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateNotificationRequest> bodies
    ) throws SafeException {
        List<Notification> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            Notification notification = new Notification();
            notification.setTitle(body.getTitle());
            notification.setBody(body.getBody());
            notification.setHeadquarterId(headquarterId);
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

    @PostMapping("/headquarters/{headquarterId}/immediate-notifications")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createManyImmediate(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody ManyRequest<CreateNotificationRequest> bodies
    ) throws SafeException {
        List<Notification> toBeInserted = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            Notification notification = new Notification();
            notification.setTitle(body.getTitle());
            notification.setBody(body.getBody());
            notification.setHeadquarterId(headquarterId);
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

    @PostMapping("/headquarters/{headquarterId}/notification")
    public ResponseEntity<BaseResponse<Notification>> createOne(
            @PathVariable("headquarterId") String headquarterId,
            @Valid @RequestBody CreateNotificationRequest body
    ) throws SafeException {
        Notification notification = new Notification();
        notification.setTitle(body.getTitle());
        notification.setBody(body.getBody());
        notification.setHeadquarterId(headquarterId);
        notification.setData(body.getData());
        notification.setCreatedAt(System.currentTimeMillis());
        notification.setNotifyAt(body.getNotifyAt());
        notification.setImage(body.getImage());
        notification.setTargetEndUser(body.getTargetEndUser());
        Notification saved = simpleNotificationRepository.save(notification);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @GetMapping("/headquarters/{headquarterId}/notifications")
    public ResponseEntity<BaseResponse<List<Notification>>> find(
            @PathVariable("headquarterId") String headquarterId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<Notification> notifications = new QueryExecutor<>(mongoTemplate, Notification.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KNotification.headquarterId)
                .addCriteriaPart(KNotification.headquarterId, Operator.EQ, headquarterId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(notifications));
    }

    @PutMapping("/headquarters/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Long>> updateOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("notificationId") String notificationId,
            @Valid @RequestBody UpdateNotificationRequest body
    ) throws SafeException {
        Update update = UpdateNotification.builder()
                .titleIfNotNull(body.getTitle())
                .bodyIfNotNull(body.getBody())
                .dataIfNotNull(body.getData())
                .notifyAtIfNotNull(body.getNotifyAt())
                .imageIfNotNull(body.getImage())
                .targetEndUserIfNotNull(body.getTargetEndUser())
                .build();
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KNotification.id).is(notificationId).and(KNotification.headquarterId).is(headquarterId)
        ), update, Notification.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).notifications(notificationId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/notifications/{notificationId}/target-end-user")
    public ResponseEntity<BaseResponse<Long>> updateTargetEndUser(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("notificationId") String notificationId,
            @Valid @RequestBody TargetEndUserRequest body
    ) throws SafeException {
        UpdateResult updateResult = mongoTemplate.updateFirst(new Query(
                Criteria.where(KNotification.id).is(notificationId).and(KNotification.headquarterId).is(headquarterId)
        ), UpdateNotification.builder().targetEndUser(body.getTargetEndUser()).build(), Notification.class);
        if (updateResult.getMatchedCount() == 0) {
            throw new NotFoundException(NS.builder().headquarters(headquarterId).notifications(notificationId));
        }
        return ResponseEntity.ok(BaseResponse.success(updateResult.getMatchedCount()));
    }

    @GetMapping("/headquarters/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Notification>> getById(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        Notification notification = mongoTemplate.findOne(new Query(
                Criteria.where(KNotification.headquarterId).is(headquarterId).and(KNotification.id).is(notificationId)
        ), Notification.class);
        if (isNull(notification)) throw new NotFoundException(NS.builder().headquarters(headquarterId).notifications(notificationId));
        return ResponseEntity.ok(BaseResponse.success(notification));
    }

    @DeleteMapping("/headquarters/{headquarterId}/notifications/{notificationId}")
    public ResponseEntity<BaseResponse<Notification>> deleteOne(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("notificationId") String notificationId
    ) throws SafeException {
        Notification notification = mongoTemplate.findOne(new Query(
                Criteria.where(KNotification.headquarterId).is(headquarterId).and(KNotification.id).is(notificationId)
        ), Notification.class);
        if (isNull(notification)) throw new NotFoundException(NS.builder().headquarters(headquarterId).notifications(notificationId));
        simpleNotificationRepository.delete(notification);
        return ResponseEntity.ok(BaseResponse.success(notification));
    }
}
