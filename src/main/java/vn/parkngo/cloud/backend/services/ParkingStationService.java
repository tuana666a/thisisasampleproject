package vn.parkngo.cloud.backend.services;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;
import vn.parkngo.cloud.backend.models.QParkingStationLinking;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@Service
public class ParkingStationService extends SimpleService<ParkingStation, ObjectId> {
    @Autowired
    private SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    public ParkingStationService() {
        super(NS.PARKING_STATION);
    }

    public List<ParkingStation> findLinkingParkingStations(ObjectId parkingStationId) {
        QParkingStationLinking q = QParkingStationLinking.parkingStationLinking;
        Set<ObjectId> ids = new HashSet<>();
        for (ParkingStationLinking linking : simpleParkingStationLinkingRepository.findAll(q.id1.eq(parkingStationId).or(q.id2.eq(parkingStationId)))) {
            ids.add(linking.getId());
        }
        List<ParkingStation> parkingStations = new LinkedList<>();
        for (ParkingStation parkingStation : simpleParkingStationRepository.findAllById(ids)) {
            parkingStations.add(parkingStation);
        }
        return parkingStations;
    }

    public boolean isLinking(ObjectId id1, ObjectId id2) {
        return simpleParkingStationLinkingRepository.existsById1AndId2(id1, id2) || simpleParkingStationLinkingRepository.existsById1AndId2(id2, id1);
    }
}
