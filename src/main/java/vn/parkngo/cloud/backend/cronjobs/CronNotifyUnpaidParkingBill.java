package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingBillStatus;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.ManyMessage;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingBillRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserNotificationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBillRepository;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;

@Component
@Slf4j
@Profile("cronjob")
public class CronNotifyUnpaidParkingBill {
    @Autowired
    private SimpleParkingBillRepository simpleParkingBillRepository;

    @Autowired
    private SimpleEndUserHasParkingBillRepository simpleEndUserHasParkingBillRepository;

    @Autowired
    private SimpleEndUserNotificationRepository simpleEndUserNotificationRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    private @Autowired MongoTemplate mongoTemplate;

    @Scheduled(cron = "0 0 8 14 * *") // every 14th of the month at 5:00 p.m
    public void notifyEndUsers() {
        List<ParkingBill> bills = mongoTemplate.find(new Query(
                Criteria.where(KParkingBill.status).is(ParkingBillStatus.UNPAID)
        ), ParkingBill.class);
        for (ParkingBill bill : bills) {
            String billId = bill.getId();
            List<EndUserNotification> notifications = new LinkedList<>();
            List<EndUserHasParkingBill> havings = mongoTemplate.find(new Query(
                    Criteria.where(KEndUserHasParkingBill.parkingBillId).is(billId)
            ), EndUserHasParkingBill.class);
            for (EndUserHasParkingBill has : havings) {
                EndUserNotification endUserNotification = new EndUserNotification();
                endUserNotification.setEndUserAccountId(has.getEndUserAccountId());
                endUserNotification.setTitle("Unpaid Bill"); // TODO get from settings by locale
                // TODO: image
                endUserNotification.setBody(String.valueOf(bill.getValue()));
                LinkedHashMap<String, String> data = new LinkedHashMap<>();
                data.put("parkingBillId", String.valueOf(bill.getId()));
                data.put("parkingBillValue", String.valueOf(bill.getValue()));
                endUserNotification.setData(data);
                endUserNotification.setCreatedAt(System.currentTimeMillis());
                notifications.add(endUserNotification);
            }

            simpleEndUserNotificationRepository.saveAll(notifications);

            ManyMessage<EndUserNotification> manyMessage = new ManyMessage<>();
            manyMessage.setData(notifications);
            log.info("notify unpaid bill {} time {}", bill.getId(), bill.getBillTimeId());
            rabbitTemplate.convertAndSend(QueueName.SEND_MANY_END_USER_PUSH_NOTIFICATION, manyMessage);
        }
    }
}
