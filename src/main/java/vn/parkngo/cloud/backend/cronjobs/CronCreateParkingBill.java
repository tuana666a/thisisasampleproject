package vn.parkngo.cloud.backend.cronjobs;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingBillStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingCardType;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingBillRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingBillRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingCardRepository;
import vn.parkngo.cloud.backend.utils.ParkingFeeUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
@Profile("cronjob")
public class CronCreateParkingBill {
    @Autowired
    private ParkingFeeUtils parkingFeeUtils;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleParkingCardRepository simpleParkingCardRepository;

    @Autowired
    private SimpleParkingBillRepository simpleParkingBillRepository;

    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserHasParkingBillRepository simpleEndUserHasParkingBillRepository;

    @Scheduled(cron = "0 0 0 1 * *") // every first date of the month
    public void run() {
        QParkingCard qCard = QParkingCard.parkingCard;
        simpleParkingCardRepository
                .findAll(qCard.type.eq(ParkingCardType.MONTHLY_TICKET)
                        .and(qCard.activateStatus.eq(ParkingCardActivateStatus.ACTIVATED)))
                .forEach(parkingCard -> {
                    ObjectId parkingCardId = parkingCard.getId();
                    LocalDate now = LocalDate.now();
                    String billTimeId = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
                    boolean isBillExists = simpleParkingBillRepository.exists(QParkingBill.parkingBill.parkingCardId.eq(parkingCardId)
                            .and(QParkingBill.parkingBill.billTimeId.eq(billTimeId)));

                    if (isBillExists) {
                        log.info("existed parking-bills {} parking-cards {}", billTimeId, parkingCardId);
                        return;
                    }

                    List<ObjectId> endUserAccountIds = new LinkedList<>();
                    simpleEndUserHasParkingBillRepository
                            .findAll(QEndUserHasParkingCard.endUserHasParkingCard.parkingCardId.eq(parkingCardId))
                            .forEach(x -> simpleEndUserAccountRepository
                                    .findById(x.getEndUserAccountId())
                                    .ifPresent(account -> endUserAccountIds.add(account.getId())));

                    Integer vehicleType = parkingCard.getParkingVehicleType();

                    Double value;
                    ObjectId parkingStationObjectId = parkingCard.getParkingStationId();
                    ObjectId headquarterObjectId = parkingCard.getHeadquarterId();

                    if (parkingStationObjectId != null) {
                        ParkingStation parkingStation = mongoTemplate.findById(parkingStationObjectId, ParkingStation.class);
                        value = parkingFeeUtils.getMonthlyParkingStationParkingFee(parkingStation, vehicleType);
                    } else if (headquarterObjectId != null) {
                        Headquarter headquarter = mongoTemplate.findById(headquarterObjectId, Headquarter.class);
                        value = parkingFeeUtils.getMonthlyHeadquarterParkingFee(headquarter, vehicleType);
                    } else {
                        // BothParkingStation And HeadquarterOfParkingCard IsNullException
                        return;
                    }

                    ParkingBill bill = new ParkingBill();
                    bill.setBillTimeId(billTimeId);
                    bill.setParkingCardId(parkingCardId);
                    bill.setParkingCardCode(parkingCard.getCode());
                    bill.setParkingStationId(parkingCard.getParkingStationId());
                    bill.setHeadquarterId(parkingCard.getHeadquarterId());
                    bill.setParkingVehiclePlateNumber(parkingCard.getParkingVehiclePlateNumber());
                    bill.setParkingVehicleType(vehicleType);
                    bill.setValue(value);
                    bill.setStatus(ParkingBillStatus.UNPAID);
                    bill.setCreatedAt(System.currentTimeMillis());

                    ParkingBill savedBill = mongoTemplate.insert(bill);

                    List<EndUserHasParkingBill> havings = endUserAccountIds.stream().map(x -> {
                        EndUserHasParkingBill has = new EndUserHasParkingBill();
                        has.setEndUserAccountId(x);
                        has.setParkingBillId(savedBill.getId());
                        return has;
                    }).collect(Collectors.toList());

                    havings.forEach(x -> log.info("savedBills {} end-users {} has parking-bills {}", savedBill.getBillTimeId(), x.getEndUserAccountId(), x.getParkingBillId()));
                    mongoTemplate.insert(havings, EndUserHasParkingBill.class);
                });
    }
}