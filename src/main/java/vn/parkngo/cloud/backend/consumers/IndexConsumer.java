package vn.parkngo.cloud.backend.consumers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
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
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingHistory;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.VIP_QR;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

import javax.annotation.PostConstruct;

@Component
@Slf4j
@Profile("consumer")
public class IndexConsumer {
    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private MongoTemplate mongoTemplate;

    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;

    @PostConstruct
    private void imAlive() {
        log.info("loaded: consumer");
    }

    @RabbitListener(queuesToDeclare = {@Queue(name = QueueName.ENSURE_INDEX, autoDelete = "false")})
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

    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = QueueName.CREATE_PARKING_HISTORY_WHEN_VIP_QR_CONFIRMED, autoDelete = "false"), exchange = @Exchange(name = NS.VIP_QR), key = RoutingKey.CONFIRMED)
    })
    public void createParkingHistoryWhenVIP_QRConfirmed(VIP_QR vipQr) {
        try {
            ParkingStation parkingStation = simpleParkingStationRepository.findById(vipQr.getParkingStationId()).orElseThrow(() -> new NotFoundException(NS.create().parkingStations(vipQr.getParkingStationId())));
            ParkingHistory parkingHistory = new ParkingHistory();

            parkingHistory.setParkingStationName(parkingStation.getName());
            parkingHistory.setParkingStationAddress(parkingStation.getAddress());
            parkingHistory.setParkingStationMapUrl(parkingStation.getMapUrl());
            parkingHistory.setParkingStationLatitude(parkingStation.getLatitude());
            parkingHistory.setParkingStationLongitude(parkingStation.getLongitude());

            parkingHistory.setParkingStationId(parkingStation.getId());
            parkingHistory.setHeadquarterId(parkingStation.getHeadquarterId());
            parkingHistory.setCustomerFullName(vipQr.getGuestFullName());
            parkingHistory.setCustomerPhoneNumber(vipQr.getGuestPhoneNumber());
            parkingHistory.setCustomerAddress(vipQr.getGuestAddress());

            parkingHistory.setParkingVehiclePlateNumber(vipQr.getParkingVehiclePlateNumber());
            parkingHistory.setParkingVehicleType(vipQr.getParkingVehicleType());
            parkingHistory.setParkingVehicleBrand(vipQr.getParkingVehicleBrand());
            parkingHistory.setParkingVehicleColor(vipQr.getParkingVehicleColor());

            parkingHistory.setCreatedAt(System.currentTimeMillis());
            ParkingHistory savedParkingHistory = mongoTemplate.save(parkingHistory);
            log.info("createParkingHistoryWhenVIP_QRConfirmed vip-qr {} parking-history {}", vipQr.getId(), savedParkingHistory.getId());
        } catch (SafeException e) {
            log.warn("createParkingHistoryWhenVIP_QRConfirmed error {}", e.toResponse());
        }
    }
}
