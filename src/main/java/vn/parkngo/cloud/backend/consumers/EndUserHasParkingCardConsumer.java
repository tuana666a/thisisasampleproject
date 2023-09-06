package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserAccountRepository;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserHasParkingCardRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.exceptions.InvalidObjectIdException;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
@Profile("consumer")
public class EndUserHasParkingCardConsumer {
    @Autowired
    private SimpleEndUserAccountRepository simpleEndUserAccountRepository;

    @Autowired
    private SimpleEndUserHasParkingCardRepository simpleEndUserHasParkingCardRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_CARD), key = RoutingKey.CREATED),
            @QueueBinding(value = @Queue(name = QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_CARD), key = RoutingKey.UPDATED),
            @QueueBinding(value = @Queue(name = QueueName.CREATE_END_USER_HAS_PARKING_CARD_BY_PHONE_NUMBER, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_CARD), key = RoutingKey.SAVED),
    })
    public void createWhenParkingCardEvent(ParkingCard parkingCard) {
        try {
            ObjectId parkingCardId = parkingCard.getId();
            String customerPhoneNumber = parkingCard.getCustomerPhoneNumber();

            if (!StringUtils.hasText(customerPhoneNumber)) {
                return;
            }

            QEndUserAccount qEndUser = QEndUserAccount.endUserAccount;
            EndUserAccount endUserAccount = simpleEndUserAccountRepository
                    .findOne(qEndUser.phoneNumber.eq(customerPhoneNumber))
                    .orElseThrow(() -> new NotFoundException(NS.create().endUsers().phoneNumbers(customerPhoneNumber)));
            // TODO: default map by phone number, in future may be there are many ways
            String reason = NS.create().phoneNumbers(customerPhoneNumber).build();

            QEndUserHasParkingCard qHas = QEndUserHasParkingCard.endUserHasParkingCard;
            ObjectId endUserAccountId = endUserAccount.getId();
            EndUserHasParkingCard existed = simpleEndUserHasParkingCardRepository
                    .findOne(qHas.parkingCardId.eq(parkingCardId).and(qHas.endUserAccountId.eq(endUserAccountId)))
                    .orElse(null);

            if (existed != null) {
                log.info("createWhenParkingCardEvent end-users {} has {} parking-cards {} existed",
                        existed.getEndUserAccountId(),
                        existed.getId(),
                        existed.getParkingCardId()
                );
                return;
            }

            EndUserHasParkingCard has = new EndUserHasParkingCard();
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

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.DELETE_END_USER_HAS_PARKING_CARD_BY_PARKING_CARD_ID, autoDelete = "false"), exchange = @Exchange(name = NS.PARKING_CARD), key = RoutingKey.NOT_FOUND),
    })
    public void deleteWhenParkingCardNotFound(String message) {
        try {
            ObjectId parkingCardId = ObjectIdUtils.force(message);
            List<EndUserHasParkingCard> toBeDeleted = new LinkedList<>();
            QEndUserHasParkingCard q = QEndUserHasParkingCard.endUserHasParkingCard;
            simpleEndUserHasParkingCardRepository.findAll(q.parkingCardId.eq(parkingCardId)).forEach(toBeDeleted::add);
            log.info("deleteWhenParkingCardNotFound {} {}", parkingCardId, toBeDeleted.stream().map(x -> x.getId()).collect(Collectors.toList()));
            simpleEndUserHasParkingCardRepository.deleteAll(toBeDeleted);
        } catch (InvalidObjectIdException e) {
            log.error("deleteWhenParkingCardNotFound", e);
        }
    }
}
