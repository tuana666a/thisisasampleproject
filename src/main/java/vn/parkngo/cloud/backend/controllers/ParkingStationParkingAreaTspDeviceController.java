package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KTspParkingStationDevice;
import vn.parkngo.cloud.backend.models.TspParkingStationDevice;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateTspParkingStationDeviceRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleTspParkingStationDeviceRepository;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
public class ParkingStationParkingAreaTspDeviceController {
    @Autowired
    private SimpleTspParkingStationDeviceRepository simpleTspParkingStationDeviceRepository;
    private @Autowired MongoTemplate mongoTemplate;

    @GetMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findAll(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId
    ) throws SafeException {
        List<TspParkingStationDevice> devices = mongoTemplate.find(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId).and(KTspParkingStationDevice.parking_area_id).is(parkingAreaId)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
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
                    device.setParking_area_id(parkingAreaId);
                    return device;
                })
                .collect(Collectors.toList());

        devices = simpleTspParkingStationDeviceRepository.saveAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }
}
