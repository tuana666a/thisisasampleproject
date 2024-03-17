package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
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
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@Component
@Slf4j
@Profile("consumer")
public class EndUserConsumer {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, autoDelete = "false"))
    public void createHasParkingCardByPhoneNumber(String parkingCardId) {
        try {
            ParkingCard parkingCard = mongoTemplate.findById(parkingCardId, ParkingCard.class);
            String customerPhoneNumber = parkingCard.getCustomerPhoneNumber();

            if (!StringUtils.hasText(customerPhoneNumber)) {
                return;
            }

            EndUserAccount endUserAccount = mongoTemplate.findOne(new Query(
                    Criteria.where(KEndUserAccount.phoneNumber).is(customerPhoneNumber)
            ), EndUserAccount.class);
            if (isNull(endUserAccount)) throw new NotFoundException(NS.builder().endUsers().phoneNumbers(customerPhoneNumber));
            // TODO: default map by phone number, in future may be there are many ways
            String reason = NS.builder().phoneNumbers(customerPhoneNumber).build();

            String endUserAccountId = endUserAccount.getId();
            EndUserHasParkingCard has = mongoTemplate.findOne(new Query(
                    Criteria.where(KEndUserHasParkingCard.parkingCardId).is(parkingCardId).and(KEndUserHasParkingCard.endUserAccountId).is(endUserAccountId)
            ), EndUserHasParkingCard.class);

            if (has != null) {
                log.info("createWhenParkingCardEvent end-users {} has {} parking-cards {} existed",
                        has.getEndUserAccountId(),
                        has.getId(),
                        has.getParkingCardId()
                );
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
                    reason
            );
        } catch (NotFoundException e) {
            log.info("createWhenParkingCardEvent {} not found", e.getId());
        }
    }

    @RabbitListener(queuesToDeclare = @Queue(name = QueueName.DELETE_END_USER_HAS_PARKING_CARD_BY_PARKING_CARD_ID, autoDelete = "false"))
    public void deleteHasParkingCardByParkingCardId(String parkingCardId) {
        List<EndUserHasParkingCard> hasList = mongoTemplate.find(new Query(
                Criteria.where(KEndUserHasParkingCard.parkingCardId).is(parkingCardId)
        ), EndUserHasParkingCard.class);
        log.info("deleteWhenParkingCardNotFound {} {}", parkingCardId, hasList.stream().map(x -> x.getId()).collect(Collectors.toList()));
        simpleEndUserHasParkingCardRepository.deleteAll(hasList);
    }
}
