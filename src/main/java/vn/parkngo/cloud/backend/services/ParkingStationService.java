package vn.parkngo.cloud.backend.services;

import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.ParkingStationCurrentStatusResponse;
import vn.parkngo.cloud.backend.repositories.*;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@Service
public class ParkingStationService extends SimpleService<ParkingStation, ObjectId> {
    private @Autowired SimpleParkingStationLinkingRepository simpleParkingStationLinkingRepository;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired SimpleParkingStationCurrentNumVehiclesRepository simpleParkingStationCurrentNumVehiclesRepository;
    private @Autowired SimpleParkingStationCurrentNumParkingCardsRepository simpleParkingStationCurrentNumParkingCardsRepository;
    private @Autowired SimpleParkingStationDeviceStatusRepository simpleParkingStationDeviceStatusRepository;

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

    public ParkingStationCurrentStatusResponse getCurrentStatusById(ObjectId parkingStationId) throws NotFoundException {
        // TODO: cache
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId).orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        ParkingStationCurrentNumVehicles currentNumVehicles = simpleParkingStationCurrentNumVehiclesRepository.findById(parkingStationId).orElse(new ParkingStationCurrentNumVehicles(parkingStationId));
        ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(parkingStationId).orElse(new ParkingStationCurrentNumParkingCards(parkingStationId));
        ParkingStationDeviceStatus deviceStatus = simpleParkingStationDeviceStatusRepository.findById(parkingStationId).orElse(new ParkingStationDeviceStatus(parkingStationId));

        ParkingStationCurrentStatusResponse currentStatusResponse = new ParkingStationCurrentStatusResponse();
        BeanUtils.copyProperties(parkingStation, currentStatusResponse);
        BeanUtils.copyProperties(currentNumVehicles, currentStatusResponse);
        BeanUtils.copyProperties(currentNumParkingCards, currentStatusResponse);
        BeanUtils.copyProperties(deviceStatus, currentStatusResponse);

        return currentStatusResponse;
    }

    public ParkingStationCurrentStatusResponse getCurrentStatusByIdAndHeadquarterId(ObjectId parkingStationId, ObjectId headquarterId) throws NotFoundException {
        // TODO: cache
        QParkingStation q = QParkingStation.parkingStation;
        ParkingStation parkingStation = simpleParkingStationRepository.findOne(q.id.eq(parkingStationId).and(q.headquarterId.eq(headquarterId))).orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        ParkingStationCurrentNumVehicles currentNumVehicles = simpleParkingStationCurrentNumVehiclesRepository.findById(parkingStationId).orElse(new ParkingStationCurrentNumVehicles(parkingStationId));
        ParkingStationCurrentNumParkingCards currentNumParkingCards = simpleParkingStationCurrentNumParkingCardsRepository.findById(parkingStationId).orElse(new ParkingStationCurrentNumParkingCards(parkingStationId));
        ParkingStationDeviceStatus deviceStatus = simpleParkingStationDeviceStatusRepository.findById(parkingStationId).orElse(new ParkingStationDeviceStatus(parkingStationId));

        ParkingStationCurrentStatusResponse currentStatusResponse = new ParkingStationCurrentStatusResponse();
        BeanUtils.copyProperties(parkingStation, currentStatusResponse);
        BeanUtils.copyProperties(currentNumVehicles, currentStatusResponse);
        BeanUtils.copyProperties(currentNumParkingCards, currentStatusResponse);
        BeanUtils.copyProperties(deviceStatus, currentStatusResponse);

        return currentStatusResponse;
    }
}
