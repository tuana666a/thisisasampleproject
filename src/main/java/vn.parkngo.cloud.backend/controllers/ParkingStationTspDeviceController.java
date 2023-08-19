package vn.parkngo.cloud.backend.controllers;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.QTspParkingStationDevice;
import vn.parkngo.cloud.backend.models.TspParkingStationDevice;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleTspParkingStationDeviceRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.merij.QueryExecutor;
import com.tuana9a.merij.exceptions.MerijException;
import com.tuana9a.merij.requests.CriteriaRequest;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationTspDeviceController {
    @Autowired
    private SimpleTspParkingStationDeviceRepository simpleTspParkingStationDeviceRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @GetMapping("/{parkingStationId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws AutoMapperException, SafeException, MerijException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<TspParkingStationDevice> devices = new QueryExecutor<>(TspParkingStationDevice.class)
                .queries(queries)
                .dropKey("parking_station_id")
                .and(CriteriaRequest.from("parking_station_id", "==", parkingStationObjectId))
                .sorts(sorts)
                .page(page).size(size)
                .find();
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/{parkingStationId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws AutoMapperException, SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        List<TspParkingStationDevice> devices = bodies.getData()
                .stream()
                .map(body -> {
                    TspParkingStationDevice device = new TspParkingStationDevice();
                    device.setId(body.getId());
                    device.setName(body.getName());
                    device.setIp(body.getIp());
                    device.setPort(body.getPort());
                    device.setRtsp_url(body.getRtsp_url());
                    device.setImage_url(body.getImage_url());
                    device.setParking_station_id(parkingStationObjectId);
                    device.setDescribe(body.getDescribe());
                    return device;
                })
                .collect(Collectors.toList());

        devices = simpleTspParkingStationDeviceRepository.saveAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PutMapping("/{parkingStationId}/tsp/devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> updateMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateTspParkingStationDeviceRequest> bodies
    ) throws AutoMapperException, SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        List<TspParkingStationDevice> devices = new LinkedList<>();

        for (UpdateTspParkingStationDeviceRequest x : bodies.getData()) {
            QTspParkingStationDevice q = QTspParkingStationDevice.tspParkingStationDevice;
            TspParkingStationDevice device = simpleTspParkingStationDeviceRepository
                    .findOne(q.id.eq(x.getId()).and(q.parking_station_id.eq(parkingStationObjectId)))
                    .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingDevices(x.getId())));
            device.setRtsp_url(x.getRtsp_url());
            device.setParking_area_id(ObjectIdUtils.optionalObjectId(x.getParking_area_id()));
            device.setParking_gate_id(ObjectIdUtils.optionalObjectId(x.getParking_gate_id()));
            device.setParking_station_id(parkingStationObjectId);
            device.setIp(x.getIp());
            device.setPort(x.getPort());
            device.setImage_url(x.getImage_url());
            device.setName(x.getName());
            device.setDescribe(x.getDescribe());
            devices.add(device);
        }

        devices = simpleTspParkingStationDeviceRepository.saveAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PutMapping("/{parkingStationId}/tsp/devices/{deviceId}/status")
    public ResponseEntity<BaseResponse<?>> updateCurrentNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody StringStatusRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        QTspParkingStationDevice q = QTspParkingStationDevice.tspParkingStationDevice;
        TspParkingStationDevice device = simpleTspParkingStationDeviceRepository
                .findOne(q.id.eq(deviceId)
                        .and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingDevices(deviceId)));

        device.setStatus(body.getStatus());

        simpleTspParkingStationDeviceRepository.save(device);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/devices/{deviceId}/parking-area-id")
    public ResponseEntity<BaseResponse<?>> updateParkingAreaId(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody IdRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        QTspParkingStationDevice q = QTspParkingStationDevice.tspParkingStationDevice;
        TspParkingStationDevice device = simpleTspParkingStationDeviceRepository
                .findOne(q.id.eq(deviceId)
                        .and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingDevices(deviceId)));

        device.setParking_area_id(ObjectIdUtils.requireObjectId(body.getId()));

        simpleTspParkingStationDeviceRepository.save(device);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/devices/{deviceId}/parking-gate-id")
    public ResponseEntity<BaseResponse<?>> updateParkingGateId(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody IdRequest body
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        String accountId = token.accountId();

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        QTspParkingStationDevice q = QTspParkingStationDevice.tspParkingStationDevice;
        TspParkingStationDevice device = simpleTspParkingStationDeviceRepository
                .findOne(q.id.eq(deviceId)
                        .and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingDevices(deviceId)));

        device.setParking_gate_id(ObjectIdUtils.requireObjectId(body.getId()));

        simpleTspParkingStationDeviceRepository.save(device);
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/{parkingStationId}/tsp/devices/{deviceId}/image/file")
    public ResponseEntity<BaseResponse<?>> updateMaxNumVehicles(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("deviceId") String deviceId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }

        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        QTspParkingStationDevice q = QTspParkingStationDevice.tspParkingStationDevice;
        TspParkingStationDevice device = simpleTspParkingStationDeviceRepository
                .findOne(q.id.eq(deviceId)
                        .and(q.parking_station_id.eq(parkingStationObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingDevices(deviceId)));

        String filename = NS.create().tspParkingDevices(deviceId).build() + "/image";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(device.getImage_file_id());

        device.setImage_file_id(fileId);

        simpleTspParkingStationDeviceRepository.save(device);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @DeleteMapping("/{parkingStationId}/tsp/devices/ids")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> deleteByIds(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @RequestParam("ids") List<String> ids
    ) throws SafeException {
        Authentication token = SecurityContextUtils.getAuthentication();
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        simpleTspParkingStationDeviceRepository.deleteAll(simpleTspParkingStationDeviceRepository.findAllById(ids));

        QTspParkingStationDevice q = QTspParkingStationDevice.tspParkingStationDevice;
        List<TspParkingStationDevice> toBeDeleted = new LinkedList<>();
        List<BaseResponse<?>> responses = ids.stream().map(id -> {
            try {
                TspParkingStationDevice device = simpleTspParkingStationDeviceRepository
                        .findOne(q.id.eq(id)
                                .and(q.parking_station_id.eq(parkingStationObjectId)))
                        .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).tspParkingDevices(id)));
                toBeDeleted.add(device);
                return BaseResponse.success();
            } catch (SafeException e) {
                return e.toResponse();
            }
        }).collect(Collectors.toList());

        simpleTspParkingStationDeviceRepository.deleteAll(toBeDeleted);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

}
