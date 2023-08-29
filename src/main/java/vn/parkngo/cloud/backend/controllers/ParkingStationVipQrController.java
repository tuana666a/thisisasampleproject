package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.VIP_QRUsingStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.libs.queryresolver.CriteriaBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryBuilder;
import vn.parkngo.cloud.backend.libs.queryresolver.QueryExecutor;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.QVIP_QR;
import vn.parkngo.cloud.backend.models.Settings;
import vn.parkngo.cloud.backend.models.VIP_QR;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateVipQrRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleVIP_QRRepository;
import vn.parkngo.cloud.backend.services.SettingsService;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.validations.NotNullObjectId;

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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size
    ) throws QueryResolverException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);

        List<VIP_QR> vipQrs = new QueryExecutor<>(VIP_QR.class)
                .builder(new QueryBuilder().queries(queries)
                        .dropKey("parkingStationId")
                        .sorts(sorts)
                        .page(page).size(size)
                        .and(CriteriaBuilder.from("parkingStationId", "==", parkingStationObjectId)))
                .find();

        return ResponseEntity.ok(BaseResponse.success(vipQrs));
    }

    @PostMapping("/{parkingStationId}/vip-qr")
    public ResponseEntity<BaseResponse<VIP_QR>> createOne(
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateVipQrRequest body
    ) throws QueryResolverException, SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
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
            @NotNullObjectId @PathVariable("parkingStationId") String parkingStationId,
            @NotNullObjectId @PathVariable("vipQrId") String vipQrId
    ) throws SafeException {
        ObjectId parkingStationObjectId = ObjectIdUtils.requireObjectId(parkingStationId);
        ObjectId vipQrObjectId = ObjectIdUtils.requireObjectId(vipQrId);
        QVIP_QR q = QVIP_QR.vIP_QR;
        VIP_QR vipQr = simpleVIPQrRepository
                .findOne(q.parkingStationId.eq(parkingStationObjectId)
                        .and(q.id.eq(vipQrObjectId)))
                .orElseThrow(() -> new NotFoundException(NS.create().parkingStations(parkingStationId).vipQrs(vipQrId)));
        simpleVIPQrRepository.delete(vipQr);
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }
}
