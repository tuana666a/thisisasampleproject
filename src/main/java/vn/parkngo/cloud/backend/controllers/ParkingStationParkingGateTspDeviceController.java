package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KTspParkingStationDevice;
import vn.parkngo.cloud.backend.models.TspParkingStationDevice;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateTspParkingStationDeviceRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleTspParkingStationDeviceRepository;
import vn.parkngo.cloud.backend.services.AuthService;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
public class ParkingStationParkingGateTspDeviceController {
    @Autowired
    private SimpleTspParkingStationDeviceRepository simpleTspParkingStationDeviceRepository;
    private @Autowired AuthService authService;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/{parkingStationId}/parking-gates/{parkingGateId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findAll(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId
    ) throws SafeException {
        List<TspParkingStationDevice> devices = mongoTemplate.find(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId).and(KTspParkingStationDevice.parking_gate_id).is(parkingGateId)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/{parkingStationId}/parking-gates/{parkingGateId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingGateId") String parkingGateId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasRoleLvGteActionLv("Post", NS.builder().parkingStations(parkingStationId));
        List<TspParkingStationDevice> devices = bodies.getData()
                .stream()
                .map(x -> {
                    TspParkingStationDevice device = new TspParkingStationDevice();
                    device.setName(x.getName());
                    device.setIp(x.getIp());
                    device.setPort(x.getPort());
                    device.setRtsp_url(x.getRtsp_url());
                    device.setImage_url(x.getImage_url());
                    device.setParking_station_id(parkingStationId);
                    device.setParking_gate_id(parkingGateId);
                    return device;
                })
                .collect(Collectors.toList());

        devices = simpleTspParkingStationDeviceRepository.saveAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }
}
