package vn.parkngo.cloud.backend.controllers;

import ai.techpro.springframework.data.mongodb.query.Opts;
import ai.techpro.springframework.data.mongodb.query.QueryResolver;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.VIP_QRUsingStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.*;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateVipQrRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleVIP_QRRepository;
import vn.parkngo.cloud.backend.services.SettingsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

import java.util.List;

@RestController
@RequestMapping("/api/parking-stations")
@Validated
@Slf4j
public class ParkingStationVipQrController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired SimpleVIP_QRRepository simpleVIPQrRepository;
    private @Autowired SettingsService settingsService;

    @GetMapping("/{parkingStationId}/vip-qr-s")
    public ResponseEntity<BaseResponse<List<VIP_QR>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        Opts opts = new Opts();
        opts.addIgnoredKeys(UpdateVIP_QR.parkingStationId);
        QueryResolver resolver = new QueryResolver(opts);
        Criteria criteria = resolver.resolveCriteria(queries).and(UpdateVIP_QR.parkingStationId).is(parkingStationObjectId);
        Sort sort = resolver.resolveSort(sorts);
        Pageable pageable = resolver.resolvePaging(page, size);
        Query query = new Query(criteria).with(sort).with(pageable);
        List<VIP_QR> vipQrs = mongoTemplate.find(query, VIP_QR.class);
        return ResponseEntity.ok(BaseResponse.success(vipQrs));
    }

    @PostMapping("/{parkingStationId}/vip-qr")
    public ResponseEntity<BaseResponse<VIP_QR>> createOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateVipQrRequest body
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationObjectId)
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId)));
        Settings settings = settingsService.load();
        VIP_QR vipQr = new VIP_QR();
        ObjectId id = new ObjectId();
        vipQr.setId(id);
        vipQr.setParkingStationId(parkingStationObjectId);
        vipQr.setHeadquarterId(parkingStation.getHeadquarterId());

        vipQr.setGuestAddress(body.getGuestAddress());
        vipQr.setGuestCompanyAddress(body.getGuestCompanyAddress());
        vipQr.setGuestCompanyName(body.getGuestCompanyName());
        vipQr.setGuestFullName(body.getGuestFullName());
        vipQr.setGuestName(body.getGuestName());
        vipQr.setGuestEmail(body.getGuestEmail());
        vipQr.setGuestPhoneNumber(body.getGuestPhoneNumber());

        vipQr.setParkingVehiclePlateNumber(body.getParkingVehiclePlateNumber());
        vipQr.setParkingVehicleType(body.getParkingVehicleType());
        vipQr.setParkingVehicleBrand(body.getParkingVehicleBrand());
        vipQr.setParkingVehicleColor(body.getParkingVehicleColor());

        vipQr.setUsingStatus(VIP_QRUsingStatus.NOT_USED);
        vipQr.setCode(id.toString());
        vipQr.setContent(settings.getVipQrBaseUrl() + id);
        vipQr.setCreatedAt(System.currentTimeMillis());

        vipQr.setStartAt(body.getStartAt());
        vipQr.setEndAt(body.getEndAt());
        vipQr.setIsDoubleCheck(body.getIsDoubleCheck());
        VIP_QR saved = mongoTemplate.save(vipQr);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @DeleteMapping("/{parkingStationId}/vip-qr-s/{vipQrId}")
    public ResponseEntity<BaseResponse<VIP_QR>> deleteOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("vipQrId") String vipQrId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.force(parkingStationId);
        ObjectId vipQrObjectId = ObjectIdUtils.force(vipQrId);
        QVIP_QR q = QVIP_QR.vIP_QR;
        VIP_QR vipQr = simpleVIPQrRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(vipQrObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).vipQrs(vipQrId)));
        simpleVIPQrRepository.delete(vipQr);
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }
}
