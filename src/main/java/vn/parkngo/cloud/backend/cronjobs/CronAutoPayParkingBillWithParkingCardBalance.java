package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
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
import vn.parkngo.cloud.backend.utils.Q;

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
                String parkingBillId = parkingBill.getId();
                String parkingCardId = parkingBill.getParkingCardId();

                if (parkingCardId == null) {
                    log.info("parking-bills {} parking-cards id is null", parkingBillId);
                    return;
                }

                QParkingCard qCard = QParkingCard.parkingCard;
                ParkingCard parkingCard = simpleParkingCardRepository
                        .findOne(qCard.id.eq(parkingCardId).and(qCard.autoPayWithBalance.eq(true)))
                        .orElseThrow(() -> new ParkingCardWithAutoPayNotFoundException(parkingCardId));

                Double value = parkingBill.getValue();
                if (parkingCard.getBalance() < value) {
                    log.info("parking-bills {} parking-cards {} balance not enough", parkingBillId, parkingCardId);
                    return;
                }
                mongoTemplate.updateFirst(Q.id(parkingCardId), new Update().inc(UpdateParkingCard.balance, -value), ParkingCard.class);
                mongoTemplate.updateFirst(Q.id(parkingBillId), new Update().set(UpdateParkingBill.status, ParkingBillStatus.PAID), ParkingBill.class);
                log.info("parking-bills {} parking-cards {} paid", parkingBillId, parkingCardId);
            } catch (ParkingCardWithAutoPayNotFoundException ignored) {
            }
        }
    }
}
