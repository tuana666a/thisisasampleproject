package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingBillStatus;
import vn.parkngo.cloud.backend.exceptions.ParkingCardWithAutoPayNotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBillRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.utils.QQuery;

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
        for (ParkingBill parkingBill : simpleParkingBillRepository.findAll(QParkingBill.parkingBill.status.eq(ParkingBillStatus.UNPAID))) {
            try {
                ObjectId parkingBillObjectId = parkingBill.getId();
                ObjectId parkingCardObjectId = parkingBill.getParkingCardId();

                if (parkingCardObjectId == null) {
                    log.info("parking-bills {} parking-cards id is null", parkingBillObjectId);
                    return;
                }

                QParkingCard qCard = QParkingCard.parkingCard;
                ParkingCard parkingCard = simpleParkingCardRepository
                        .findOne(qCard.id.eq(parkingCardObjectId).and(qCard.autoPayWithBalance.eq(true)))
                        .orElseThrow(() -> new ParkingCardWithAutoPayNotFoundException(String.valueOf(parkingCardObjectId)));

                Double value = parkingBill.getValue();
                if (parkingCard.getBalance() < value) {
                    log.info("parking-bills {} parking-cards {} balance not enough", parkingBillObjectId, parkingCardObjectId);
                    return;
                }
                mongoTemplate.updateFirst(QQuery.idIs(parkingCardObjectId), new Update().inc(UParkingCard.balance, -value), ParkingCard.class);
                mongoTemplate.updateFirst(QQuery.idIs(parkingBillObjectId), new Update().set(UParkingBill.status, ParkingBillStatus.PAID), ParkingBill.class);
                log.info("parking-bills {} parking-cards {} paid", parkingBillObjectId, parkingCardObjectId);
            } catch (ParkingCardWithAutoPayNotFoundException ignored) {
            }
        }
    }
}
