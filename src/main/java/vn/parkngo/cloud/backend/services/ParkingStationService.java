package vn.parkngo.cloud.backend.services;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;
import vn.parkngo.cloud.backend.models.QParkingStation;
import vn.parkngo.cloud.backend.models.QParkingStationLinking;
import vn.parkngo.cloud.backend.payloads.ParkingStationCurrentStatus;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationLinkingRepository;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@Service
public class ParkingStationService {
    private @Autowired SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;

    public ParkingStationService() {
    }

    public List<ParkingStation> findLinkingParkingStations(String parkingStationId) {
        QParkingStationLinking q = QParkingStationLinking.parkingStationLinking;
        Set<String> ids = new HashSet<>();
        for (ParkingStationLinking linking : simpleParkingStationLinkingRepository.findAll(q.id1.eq(parkingStationId).or(q.id2.eq(parkingStationId)))) {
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
        ParkingStation parkingStation = simpleParkingStationRepository.findOne(QParkingStation.parkingStation.id.eq(parkingStationId).and(QParkingStation.parkingStation.headquarterId.eq(headquarterId))).orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        ParkingStationCurrentStatus currentStatusResponse = new ParkingStationCurrentStatus();
        BeanUtils.copyProperties(parkingStation, currentStatusResponse);
        return currentStatusResponse;
    }
}
