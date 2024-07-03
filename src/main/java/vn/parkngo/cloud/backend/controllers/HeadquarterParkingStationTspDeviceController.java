package vn.parkngo.cloud.backend.controllers;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.UpdateResult;
import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.*;
import vn.parkngo.cloud.backend.services.AuthService;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
public class HeadquarterParkingStationTspDeviceController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired AuthService authService;
    private @Autowired GridFsTemplate gridFsTemplate;
    private @Autowired SimpleGridFsService simpleGridFsService;

    @GetMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> findTspDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {
        authService.hasActionName("Get", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<TspParkingStationDevice> devices = new QueryExecutor<>(mongoTemplate, TspParkingStationDevice.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KTspParkingStationDevice.parking_station_id)
                .addCriteriaPart(KTspParkingStationDevice.parking_station_id, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PostMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices")
    public ResponseEntity<BaseResponse<List<TspParkingStationDevice>>> createManyTspDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<CreateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Post", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        List<TspParkingStationDevice> devices = bodies.getData().stream().map(body -> {
            TspParkingStationDevice device = new TspParkingStationDevice();
            device.setId(body.getId());
            device.setName(body.getName());
            device.setIp(body.getIp());
            device.setPort(body.getPort());
            device.setRtsp_url(body.getRtsp_url());
            device.setImage_url(body.getImage_url());
            device.setParking_station_id(parkingStationId);
            device.setDescribe(body.getDescribe());
            return device;
        }).collect(Collectors.toList());
        mongoTemplate.insertAll(devices);
        return ResponseEntity.ok(BaseResponse.success(devices));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices")
    public ResponseEntity<BaseResponse<Integer>> updateManyTspDevices(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @Valid @RequestBody ManyRequest<UpdateTspParkingStationDeviceRequest> bodies
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, TspParkingStationDevice.class);
        for (UpdateTspParkingStationDeviceRequest body : bodies.getData()) {
            String deviceId = body.getId();
            Update update = UpdateTspParkingStationDevice.builder()
                    .rtsp_urlIfNotNull(body.getRtsp_url())
                    .parking_area_idIfNotNull(body.getParking_area_id())
                    .parking_gate_idIfNotNull(body.getParking_gate_id())
                    .ipIfNotNull(body.getIp())
                    .portIfNotNull(body.getPort())
                    .image_urlIfNotNull(body.getImage_url())
                    .nameIfNotNull(body.getName())
                    .describeIfNotNull(body.getDescribe())
                    .build();
            bulkOps.updateOne(new Query(
                    Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId)
            ), update);
        }
        BulkWriteResult bulkResult = bulkOps.execute();
        return ResponseEntity.ok(BaseResponse.success(bulkResult.getMatchedCount()));
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/status")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceStatus(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody StringStatusRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Query q = new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateTspParkingStationDevice.builder().status(body.getStatus()).build(), TspParkingStationDevice.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/parking-area-id")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceParkingAreaId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody IdRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Query q = new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateTspParkingStationDevice.builder().parking_area_id(body.getId()).build(), TspParkingStationDevice.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/parking-gate-id")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceParkingGateId(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @Valid @RequestBody IdRequest body
    ) throws SafeException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        Query q = new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId));
        UpdateResult updateResult = mongoTemplate.updateFirst(q, UpdateTspParkingStationDevice.builder().parking_gate_id(body.getId()).build(), TspParkingStationDevice.class);
        if (updateResult.getMatchedCount() == 0) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));
        return ResponseEntity.ok(BaseResponse.success());
    }

    @PutMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/{deviceId}/image/file")
    public ResponseEntity<BaseResponse<?>> updateTspDeviceImageFile(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("deviceId") String deviceId,
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        authService.hasActionName("Put", NS.builder().headquarters(headquarterId));
        if (file == null) {
            throw new NoFileUploadException("file");
        }
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        TspParkingStationDevice device = mongoTemplate.findOne(new Query(
                Criteria.where(KTspParkingStationDevice.id).is(deviceId).and(KTspParkingStationDevice.parking_station_id).is(parkingStationId)
        ), TspParkingStationDevice.class);
        if (isNull(device)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).tspParkingDevices(deviceId));

        String filename = NS.builder().tspParkingDevices(deviceId).build() + "/image";
        Document metadata = new Document();
        metadata.append("contentType", Optional.ofNullable(file.getContentType()).orElse("image/jpeg"));
        metadata.append("originalFileName", file.getOriginalFilename());
        metadata.append("createdAt", System.currentTimeMillis());
        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, metadata);

        simpleGridFsService.deleteById(device.getImage_file_id());
        mongoTemplate.updateFirst(new Query(Criteria.where(KTspParkingStationDevice.id).is(deviceId)),
                UpdateTspParkingStationDevice.builder().image_file_id(fileId).build(),
                TspParkingStationDevice.class);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @DeleteMapping("/headquarters/{headquarterId}/parking-stations/{parkingStationId}/tsp-devices/ids")
    public ResponseEntity<BaseResponse<?>> deleteTspDevicesByIds(
            @PathVariable("headquarterId") String headquarterId,
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam("ids") List<String> ids
    ) throws SafeException {
        authService.hasActionName("Delete", NS.builder().headquarters(headquarterId));
        ParkingStation parkingStation = mongoTemplate.findOne(new Query(
                Criteria.where(KParkingStation.id).is(parkingStationId).and(KParkingStation.headquarterId).is(headquarterId)
        ), ParkingStation.class);
        if (isNull(parkingStation)) throw new NotFoundException(NS.builder().headquarters(headquarterId).parkingStations(parkingStationId));
        mongoTemplate.remove(new Query(
                Criteria.where(KTspParkingStationDevice.parking_station_id).is(parkingStationId)
                        .and(KTspParkingStationDevice.id).in(ids)
        ), TspParkingStationDevice.class);
        return ResponseEntity.ok(BaseResponse.success());
    }
}
