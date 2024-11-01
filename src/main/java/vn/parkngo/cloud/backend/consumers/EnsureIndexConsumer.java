package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mapping.context.MappingContext;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexDefinition;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.index.IndexResolver;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.QueueName;

@Component
@Slf4j
@Profile("consumer")
public class EnsureIndexConsumer {
    private @Autowired MongoTemplate mongoTemplate;

    @RabbitListener(queuesToDeclare = { @Queue(name = QueueName.ensureIndex, autoDelete = "false") })
    public void ensureIndex(String ignored) {
        MappingContext<? extends MongoPersistentEntity<?>, MongoPersistentProperty> mappingContext = mongoTemplate.getConverter().getMappingContext();
        IndexResolver resolver = new MongoPersistentEntityIndexResolver(mappingContext);
        // consider only entities that are annotated with @Document
        mappingContext.getPersistentEntities()
                .stream()
                .filter(x -> x.isAnnotationPresent(Document.class))
                .forEach(x -> {
                    try {
                        IndexOperations indexOps = mongoTemplate.indexOps(x.getType());
                        for (IndexDefinition y : resolver.resolveIndexFor(x.getType())) {
                            indexOps.ensureIndex(y);
                            log.info("ensureIndex {} {}", x.getType().getSimpleName(), y.getIndexKeys().toJson());
                        }
                    } catch (Exception e) {
                        log.error(x.getType().getName(), e);
                    }
                });
    }
}
