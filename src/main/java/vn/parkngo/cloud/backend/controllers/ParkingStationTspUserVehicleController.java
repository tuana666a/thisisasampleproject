package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateTspUserVehicleRequest;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.UpdateTspUserVehicleRequest;
import vn.parkngo.cloud.backend.repositories.SimpleTspUserVehicleRepository;
import vn.parkngo.cloud.backend.services.SimpleTspUserVehicleService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaRequest;

import javax.validation.constraints.NotBlank;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
@Slf4j
public class ParkingStationTspUserVehicleController {
    @Autowired
    private SimpleTspUserVehicleRepository simpleTspUserVehicleRepository;

    @Autowired
    private IAutoMapper autoMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SimpleTspUserVehicleService simpleTspUserVehicleService;

    @PostMapping("/{parkingStationId}/tsp/user-vehicles")
    public ResponseEntity<BaseResponse<List<BaseResponse<?>>>> createMany(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<CreateTspUserVehicleRequest> bodies
    ) throws SafeException, AutoMapperException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        List<TspUserVehicle> toBeSaved = new LinkedList<>();
        List<BaseResponse<?>> responses = bodies.getData().stream().map(body -> {
            try {
                TspUserVehicle userVehicle = new TspUserVehicle();

                userVehicle.setId(body.getId() == null ? UUID.randomUUID().toString() : body.getId());
                userVehicle.setParking_station_id(parkingStationObjectId);

                userVehicle.setUser(autoMapper.convert(body.getUser(), TspUser.class));
                userVehicle.setVehicle(autoMapper.convert(body.getVehicle(), TspVehicle.class));
                userVehicle.setTicket(autoMapper.convert(body.getTicket(), TspTicket.class));

                userVehicle.setIs_disable(body.getIs_disable());
                userVehicle.setIo_status(body.getIo_status());
                userVehicle.setIs_lost(body.getIs_lost());

                toBeSaved.add(userVehicle);
                return BaseResponse.success();
            } catch (AutoMapperException e) {
                return BaseResponse.failed().message(e.getMessage());
            }
        }).collect(Collectors.toList());
        simpleTspUserVehicleService.saveAll(toBeSaved);
        return ResponseEntity.ok(BaseResponse.success(responses));
    }

    @PutMapping("/{parkingStationId}/tsp/user-vehicles/{uvId}")
    public ResponseEntity<BaseResponse<?>> updateOne(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotBlank @PathVariable("uvId") String uvId,
            @RequestBody UpdateTspUserVehicleRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        TspUserVehicle userVehicle = simpleTspUserVehicleRepository
                .findOne(QTspUserVehicle.tspUserVehicle.parking_station_id.eq(parkingStationObjectId)
                        .and(QTspUserVehicle.tspUserVehicle.id.eq(uvId)))
                .orElseGet(() -> {
                    TspUserVehicle n = new TspUserVehicle();
                    n.setId(uvId);
                    return n;
                });
        userVehicle.getUser().setFullname(body.getFullname());
        userVehicle.getUser().setAvatar(body.getAvatar());
        userVehicle.getUser().setType(body.getType());
        userVehicle.getUser().setDepartment(body.getDepartment());
        userVehicle.getUser().setEmail(body.getEmail());
        userVehicle.getUser().setPhone(body.getPhone());
        userVehicle.getUser().setNearcard(body.getNearcard());
        userVehicle.getUser().setFace_id(body.getFace_id());
        userVehicle.getUser().setProfile(body.getProfile());
        simpleTspUserVehicleRepository.save(userVehicle);

        return ResponseEntity.ok(BaseResponse.success());
    }

    @GetMapping("/{parkingStationId}/tsp/user-vehicles/{uvId}")
    public ResponseEntity<BaseResponse<TspUserVehicle>> findById(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotBlank @PathVariable("uvId") String uvId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        TspUserVehicle userVehicle = simpleTspUserVehicleRepository
                .findOne(QTspUserVehicle.tspUserVehicle.parking_station_id.eq(parkingStationObjectId)
                        .and(QTspUserVehicle.tspUserVehicle.id.eq(uvId)))
                .orElseThrow(() -> new NotFoundException(NS.create().tspUserVehicles(uvId)));
        return ResponseEntity.ok(BaseResponse.success(userVehicle));
    }

    @GetMapping("/{parkingStationId}/tsp/user-vehicles")
    public ResponseEntity<BaseResponse<List<TspUserVehicle>>> find(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws QueryResolverException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        List<TspUserVehicle> uvs = new QueryExecutor<>(TspUserVehicle.class)
                .queries(queries)
                .dropKey("parking_station_id")
                .sorts(sorts)
                .page(page).size(size)
                .and(CriteriaRequest.from("parking_station_id", "==", parkingStationObjectId))
                .find();

        return ResponseEntity.ok(BaseResponse.success(uvs));
    }
}
