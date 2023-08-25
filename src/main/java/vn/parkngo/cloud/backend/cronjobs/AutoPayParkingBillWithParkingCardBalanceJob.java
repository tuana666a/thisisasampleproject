package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingBillStatus;
import vn.parkngo.cloud.backend.exceptions.ParkingCardWithAutoPayNotFoundException;
import vn.parkngo.cloud.backend.models.ParkingBill;
import vn.parkngo.cloud.backend.models.ParkingCard;
import vn.parkngo.cloud.backend.models.QParkingBill;
import vn.parkngo.cloud.backend.models.QParkingCard;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBillRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;

@Component
@Slf4j
public class AutoPayParkingBillWithParkingCardBalanceJob {
    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingBillRepository simpleParkingBillRepository;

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

                ParkingCard parkingCard = simpleParkingCardRepository
                        .findOne(QParkingCard.parkingCard.id.eq(parkingCardObjectId)
                                .and(QParkingCard.parkingCard.autoPayWithBalance.eq(true)))
                        .orElseThrow(() -> new ParkingCardWithAutoPayNotFoundException(String.valueOf(parkingCardObjectId)));

                Double value = parkingBill.getValue();
                if (parkingCard.getBalance() < value) {
                    log.info("parking-bills {} parking-cards {} balance not enough", parkingBillObjectId, parkingCardObjectId);
                    return;
                }
                parkingCard.setBalance(parkingCard.getBalance() - value);
                simpleParkingCardRepository.save(parkingCard);
                parkingBill.setStatus(ParkingBillStatus.PAID);
                simpleParkingBillRepository.save(parkingBill);
                log.info("parking-bills {} parking-cards {} paid", parkingBillObjectId, parkingCardObjectId);
            } catch (ParkingCardWithAutoPayNotFoundException e) {

            }
        }
    }
}
