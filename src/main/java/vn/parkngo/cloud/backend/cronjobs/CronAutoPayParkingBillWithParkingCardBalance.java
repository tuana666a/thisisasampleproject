package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingBillStatus;
import vn.parkngo.cloud.backend.exceptions.ParkingCardWithAutoPayNotFoundException;
import vn.parkngo.cloud.backend.models.KParkingBill;
import vn.parkngo.cloud.backend.models.KParkingCard;
import vn.parkngo.cloud.backend.models.ParkingBill;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBillRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;

import java.util.List;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("cronjob")
public class CronAutoPayParkingBillWithParkingCardBalance {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingBillRepository simpleParkingBillRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @Scheduled(cron = "0 0 17 * * *") // every day at 17:00
    public void run() {
        List<ParkingBill> bills = mongoTemplate.find(new Query(
                Criteria.where(KParkingBill.status).is(ParkingBillStatus.UNPAID)
        ), ParkingBill.class);
        for (ParkingBill parkingBill : bills) {
            try {
                String parkingBillId = parkingBill.getId();
                String parkingCardId = parkingBill.getParkingCardId();

                if (parkingCardId == null) {
                    log.info("parking-bills {} parking-cards id is null", parkingBillId);
                    return;
                }
                ParkingCard parkingCard = mongoTemplate.findOne(new Query(
                        Criteria.where(KParkingCard.id).is(parkingCardId).and(KParkingCard.autoPayWithBalance).is(true)
                ), ParkingCard.class);

                if (isNull(parkingCard)) throw new ParkingCardWithAutoPayNotFoundException(parkingCardId);

                Double value = parkingBill.getValue();
                if (parkingCard.getBalance() < value) {
                    log.info("parking-bills {} parking-cards {} balance not enough", parkingBillId, parkingCardId);
                    return;
                }
                mongoTemplate.updateFirst(new Query(Criteria.where(KParkingCard.id).is(parkingCardId)),
                        new Update().inc(KParkingCard.balance, -value),
                        ParkingCard.class);
                mongoTemplate.updateFirst(new Query(Criteria.where(KParkingBill.id).is(parkingBillId)),
                        new Update().set(KParkingBill.status, ParkingBillStatus.PAID),
                        ParkingBill.class);
                log.info("parking-bills {} parking-cards {} paid", parkingBillId, parkingCardId);
            } catch (ParkingCardWithAutoPayNotFoundException ignored) {
            }
        }
    }
}
