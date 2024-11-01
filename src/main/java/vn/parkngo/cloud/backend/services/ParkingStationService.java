package vn.parkngo.cloud.backend.services;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.KParkingStationLinking;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;
import vn.parkngo.cloud.backend.payloads.CorrectParkingStationRequest;
import vn.parkngo.cloud.backend.payloads.ParkingStationCurrentStatus;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationLinkingRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.util.Objects.isNull;

@Service
public class ParkingStationService {
    private @Autowired SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;

    public List<ParkingStation> findLinkingParkingStations(String parkingStationId) {
        Set<String> ids = new HashSet<>();
        List<ParkingStationLinking> linkings = mongoTemplate.find(new Query(new Criteria().orOperator(
                Criteria.where(KParkingStationLinking.id1).is(parkingStationId),
                Criteria.where(KParkingStationLinking.id2).is(parkingStationId))),
                ParkingStationLinking.class);
        for (ParkingStationLinking linking : linkings) {
            ids.add(linking.getId());
        }
        List<ParkingStation> parkingStations = mongoTemplate.find(new Query(Criteria.where(KParkingStation.id).in(ids)),
                ParkingStation.class);
        return parkingStations;
    }

    public boolean isLinking(String id1, String id2) {
        return simpleParkingStationLinkingRepository.existsById1AndId2(id1, id2)
                || simpleParkingStationLinkingRepository.existsById1AndId2(id2, id1);
    }

    public ParkingStationCurrentStatus getCurrentStatusById(String parkingStationId) throws NotFoundException {
        // TODO: cache
        ParkingStation parkingStation = mongoTemplate.findById(parkingStationId, ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        ParkingStationCurrentStatus currentStatusResponse = new ParkingStationCurrentStatus();
        BeanUtils.copyProperties(parkingStation, currentStatusResponse);
        return currentStatusResponse;
    }

    public ParkingStationCurrentStatus getCurrentStatusByIdAndHeadquarterId(String parkingStationId,
            String headquarterId) throws NotFoundException {
        // TODO: cache
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(Criteria.where(KParkingStation.id)
                .is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)), ParkingStation.class);
        if (isNull(parkingStation))
            throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        ParkingStationCurrentStatus currentStatusResponse = new ParkingStationCurrentStatus();
        BeanUtils.copyProperties(parkingStation, currentStatusResponse);
        return currentStatusResponse;
    }

    public String getThenCorrectTspDownStreamOpLogUserVehicleCollectionName(ParkingStation parkingStation) {
        var collectionName = parkingStation.getTspDownStreamOpLogUserVehicleCollectionName();
        if (!isNull(collectionName)) {
            return collectionName;
        }
        collectionName = "tspDownStreamOpLogUserVehicle_" + parkingStation.getId().split("-")[1];
        var correctRequest = new CorrectParkingStationRequest();
        correctRequest.setParkingStationId(parkingStation.getId());
        correctRequest.setTspDownStreamOpLogUserVehicleCollectionName(collectionName);
        rabbitTemplate.convertAndSend(QueueName.correctParkingStationTspDownStreamOpLogUserVehicleCollectionName, correctRequest);
        return collectionName;
    }

    public String getThenCorrectTspSystemLogCollectionName(ParkingStation parkingStation) {
        var collectionName = parkingStation.getTspSystemLogCollectionName();
        if (!isNull(collectionName)) {
            return collectionName;
        }
        collectionName = "tspSystemLog_" + parkingStation.getId().split("-")[1];
        var correctRequest = new CorrectParkingStationRequest();
        correctRequest.setParkingStationId(parkingStation.getId());
        correctRequest.setTspSystemLogCollectionName(collectionName);
        rabbitTemplate.convertAndSend(QueueName.correctParkingStationTspSystemLogCollectionName, correctRequest);
        return collectionName;
    }

    public String getThenCorrectTspParkingHistoryCollectionName(ParkingStation parkingStation) {
        var collectionName = parkingStation.getTspParkingHistoryCollectionName();
        if (!isNull(collectionName)) {
            return collectionName;
        }
        collectionName = "tspParkingHistory_" + parkingStation.getId().split("-")[1];
        var correctRequest = new CorrectParkingStationRequest();
        correctRequest.setParkingStationId(parkingStation.getId());
        correctRequest.setTspParkingHistoryCollectionName(collectionName);
        rabbitTemplate.convertAndSend(QueueName.correctParkingStationTspParkingHistoryCollectionName, correctRequest);
        return collectionName;
    }

    public String getThenCorrectTspUserVehicleCollectionName(ParkingStation parkingStation) {
        var collectionName = parkingStation.getTspUserVehicleCollectionName();
        if (!isNull(collectionName)) {
            return collectionName;
        }
        collectionName = "tspUserVehicle_" + parkingStation.getId().split("-")[1];
        var correctRequest = new CorrectParkingStationRequest();
        correctRequest.setParkingStationId(parkingStation.getId());
        correctRequest.setTspUserVehicleCollectionName(collectionName);
        rabbitTemplate.convertAndSend(QueueName.correctParkingStationTspUserVehicleCollectionName, correctRequest);
        return collectionName;
    }

    public String getThenCorrectTspAbnormalParkingHistoryCollectionName(ParkingStation parkingStation) {
        var collectionName = parkingStation.getTspAbnormalParkingHistoryCollectionName();
        if (!isNull(collectionName)) {
            return collectionName;
        }
        collectionName = "tspAbnormalParkingHistory_" + parkingStation.getId().split("-")[1];
        var correctRequest = new CorrectParkingStationRequest();
        correctRequest.setParkingStationId(parkingStation.getId());
        correctRequest.setTspAbnormalParkingHistoryCollectionName(collectionName);
        rabbitTemplate.convertAndSend(QueueName.correctParkingStationTspAbnormalParkingHistoryCollectionName, correctRequest);
        return collectionName;
    }
}
