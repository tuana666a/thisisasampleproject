package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.EndUserRegisterParkingStationMessage;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class EndUserHasParkingCardConsumer {
    @Autowired
    private SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;

    @Autowired
    private MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.createEndUserHasParkingCardFromParkingCardPhoneNumber, autoDelete = "false"))
    public void createByPhoneNumber(ParkingCard parkingCard) {
        try {
            String parkingCardId = parkingCard.getId();
            String customerPhoneNumber = parkingCard.getCustomerPhoneNumber();

            if (!StringUtils.hasText(customerPhoneNumber)) {
                return;
            }

            EndUserAccount endUserAccount = mongoTemplate.findOne(new Query(
                    Criteria.where(KEndUserAccount.phoneNumber).is(customerPhoneNumber)), EndUserAccount.class);
            if (isNull(endUserAccount))
                throw new NotFoundException(NS.builder().endUsers().phoneNumbers(customerPhoneNumber));
            // TODO: default map by phone number, in future may be there are many ways
            String reason = NS.builder().phoneNumbers(customerPhoneNumber).build();

            String endUserAccountId = endUserAccount.getId();
            EndUserHasParkingCard has = mongoTemplate.findOne(new Query(
                    Criteria.where(KEndUserHasParkingCard.parkingCardId).is(parkingCardId)
                            .and(KEndUserHasParkingCard.endUserAccountId).is(endUserAccountId)),
                    EndUserHasParkingCard.class);

            if (has != null) {
                log.info("createWhenParkingCardEvent end-users {} has {} parking-cards {} existed",
                        has.getEndUserAccountId(),
                        has.getId(),
                        has.getParkingCardId());
                return;
            }

            has = new EndUserHasParkingCard();
            has.setEndUserAccountId(endUserAccountId);
            has.setParkingCardId(parkingCardId);
            has.setDescribe(reason);
            EndUserHasParkingCard inserted = mongoTemplate.insert(has);

            log.info("createWhenParkingCardEvent end-users {} has {} parking-cards {} inserted reason {}",
                    inserted.getEndUserAccountId(),
                    inserted.getId(),
                    inserted.getParkingCardId(),
                    reason);
        } catch (NotFoundException e) {
            log.info("createWhenParkingCardEvent {} not found", e.getId());
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.deleteEndUserHasParkingCardWhenParkingCardDeleted, autoDelete = "false"))
    public void deleteEndUserHasParkingCardWhenParkingCardDeleted(ParkingCard parkingCard) {
        String parkingCardId = parkingCard.getId();
        List<EndUserHasParkingCard> havings = mongoTemplate.find(new Query(
                Criteria.where(KEndUserHasParkingCard.parkingCardId).is(parkingCardId)), EndUserHasParkingCard.class);
        log.info("deleteEndUserHasParkingCardWhenParkingCardDeleted parkingCard {} havings {}", parkingCardId,
                havings.stream().map(x -> x.getId()).collect(Collectors.toList()));
        simpleEndUserHasParkingCardRepository.deleteAll(havings);
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.whenEndUserRegisterParkingStation, autoDelete = "false"))
    public void whenEndUserRegisterParkingStation(EndUserRegisterParkingStationMessage message) {
        var parkingStationId = message.getParkingStationId();
        var parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation)) {
            log.warn("whenEndUserRegisterParkingStation parkingStation {} not found", parkingStationId);
            return;
        }
        if (parkingStation.getIsTspBackSyncEnabled()) {
            rabbitTemplate.convertAndSend(QueueName.createTspDownstreamOpLogUserVehicleWhenEndUserRegisterParkingStation, message);
        }
    }
}
