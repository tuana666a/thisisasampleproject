package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.QTspParkingStationDevice;
import vn.parkngo.cloud.backend.models.TspParkingStationDevice;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateTspParkingStationDeviceRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleTspParkingStationDeviceRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
public class ParkingStationParkingAreaTspDeviceController {
    @Autowired
    private SimpleTspParkingStationDeviceRepository simpleTspParkingStationDeviceRepository;

    @GetMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findAll(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.requireObjectId(parkingAreaId);
        QTspParkingStationDevice q = QTspParkingStationDevice.tspParkingStationDevice;
        List<TspParkingStationDevice> devices = new LinkedList<>();
        simpleTspParkingStationDeviceRepository.findAll(q.parking_station_id.eq(parkingStationObjectId).and(q.parking_area_id.eq(parkingAreaObjectId))).forEach(x -> devices.add(x));
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/{parkingStationId}/parking-areas/{parkingAreaId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("parkingAreaId") String parkingAreaId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws AutoMapperException, SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId parkingAreaObjectId = ObjectIdUtils.requireObjectId(parkingAreaId);

        List<TspParkingStationDevice> devices = bodies.getData()
                .stream()
                .map(x -> {
                    TspParkingStationDevice device = new TspParkingStationDevice();
                    device.setName(x.getName());
                    device.setIp(x.getIp());
                    device.setPort(x.getPort());
                    device.setRtsp_url(x.getRtsp_url());
                    device.setImage_url(x.getImage_url());
                    device.setParking_station_id(parkingStationObjectId);
                    device.setParking_area_id(parkingAreaObjectId);
                    return device;
                })
                .collect(Collectors.toList());

        devices = simpleTspParkingStationDeviceRepository.saveAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }
}
