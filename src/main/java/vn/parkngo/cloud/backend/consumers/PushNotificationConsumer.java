package vn.parkngo.cloud.backend.consumers;

import com.google.firebase.messaging.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.models.EndUserFirebaseMessagingToken;
import vn.parkngo.cloud.backend.models.EndUserNotification;
import vn.parkngo.cloud.backend.payloads.ManyMessage;
import vn.parkngo.cloud.backend.repositories.SimpleEndUserFirebaseMessagingTokenRepository;

import java.util.LinkedList;
import java.util.List;

@Component
@Slf4j
@Profile("consumer")
public class PushNotificationConsumer {
    @Autowired
    private FirebaseMessaging firebaseMessaging;

    @Autowired
    private SimpleEndUserFirebaseMessagingTokenRepository simpleEndUserFirebaseMessagingTokenRepository;

    @RabbitListener(queuesToDeclare = {@Queue(name = QueueName.SEND_MANY_END_USER_PUSH_NOTIFICATION, autoDelete = "false")})
    public void sendToManyEndUsers(ManyMessage<EndUserNotification> messages) {
        try {
            List<Message> batch = new LinkedList<>();
            for (EndUserNotification notification : messages.getData()) {
                List<EndUserFirebaseMessagingToken> tokens = simpleEndUserFirebaseMessagingTokenRepository.findByEndUserAccountId(notification.getEndUserAccountId());
                for (EndUserFirebaseMessagingToken token : tokens) {
                    Notification n = Notification.builder()
                            .setTitle(notification.getTitle())
                            .setImage(notification.getImage())
                            .setBody(notification.getBody())
                            .build();
                    Message m = Message.builder()
                            .setNotification(n)
                            .setToken(token.getToken())
                            .build();
                    batch.add(m);
                }
            }
            if (batch.size() == 0) {
                log.warn("sendMany {} no tokens found", messages.getData().size());
                return;
            }
            BatchResponse batchResponse = firebaseMessaging.sendAll(batch);
            log.info("sendMany success {} failed {}", batchResponse.getSuccessCount(), batchResponse.getFailureCount());
            if (batchResponse.getFailureCount() != 0) {
                for (SendResponse response : batchResponse.getResponses()) {
                    log.warn("sendMany {}", response.getException().getMessage());
                }
            }
        } catch (FirebaseMessagingException e) {
            log.error("sendMany: Firebase Error", e);
        } catch (Exception e) {
            log.error("sendMany", e);
        }
    }
}
