package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.TspUpstreamOpLogAbnormalParkingHistory;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.ManyRequest;
import vn.parkngo.cloud.backend.payloads.Op;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.services.SimpleGridFsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
public class ParkingStationTspUpstreamAbnormalParkingHistoryController {
    @Autowired
    private SimpleParkingStationRepository simpleParkingStationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private SimpleGridFsService simpleGridFsService;

    @PostMapping("/{parkingStationId}/tsp-upstream/abnormal-parking-histories/op-logs")
    public ResponseEntity<BaseResponse<?>> createMany(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody ManyRequest<Op<Object>> bodies
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        TspUpstreamOpLogAbnormalParkingHistory opLog = new TspUpstreamOpLogAbnormalParkingHistory();
        opLog.setCreatedAt(System.currentTimeMillis());
        opLog.setParkingStationId(parkingStationObjectId);
        opLog.setOps(bodies.getData());
        mongoTemplate.save(opLog);
        // TODO: send to queue to process later
        return ResponseEntity.ok(BaseResponse.success());
    }
}
