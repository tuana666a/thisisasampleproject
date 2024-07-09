package vn.parkngo.cloud.backend.services;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.KParkingStation;
import vn.parkngo.cloud.backend.models.KParkingStationLinking;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;
import vn.parkngo.cloud.backend.payloads.ParkingStationCurrentStatus;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import static java.util.Objects.isNull;

@Service
public class ParkingStationService {
    private @Autowired SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired MongoTemplate mongoTemplate;

    public List<ParkingStation> findLinkingParkingStations(String parkingStationId) {
        Set<String> ids = new HashSet<>();
        List<ParkingStationLinking> linkings = mongoTemplate.find(new Query(
                new Criteria().orOperator(
                        Criteria.where(KParkingStationLinking.id1).is(parkingStationId),
                        Criteria.where(KParkingStationLinking.id2).is(parkingStationId)
                )
        ), ParkingStationLinking.class);
        for (ParkingStationLinking linking : linkings) {
            ids.add(linking.getId());
        }
        List<ParkingStation> parkingStations = new LinkedList<>();
        for (ParkingStation parkingStation : simpleParkingStationRepository.findAllById(ids)) {
            parkingStations.add(parkingStation);
        }
        return parkingStations;
    }

    public boolean isLinking(String id1, String id2) {
        return simpleParkingStationLinkingRepository.existsById1AndId2(id1, id2) || simpleParkingStationLinkingRepository.existsById1AndId2(id2, id1);
    }

    public ParkingStationCurrentStatus getCurrentStatusById(String parkingStationId) throws NotFoundException {
        // TODO: cache
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId).orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        ParkingStationCurrentStatus currentStatusResponse = new ParkingStationCurrentStatus();
        BeanUtils.copyProperties(parkingStation, currentStatusResponse);
        return currentStatusResponse;
    }

    public ParkingStationCurrentStatus getCurrentStatusByIdAndHeadquarterId(String parkingStationId, String headquarterId) throws NotFoundException {
        // TODO: cache
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId));
        ParkingStationCurrentStatus currentStatusResponse = new ParkingStationCurrentStatus();
        BeanUtils.copyProperties(parkingStation, currentStatusResponse);
        return currentStatusResponse;
    }
}
