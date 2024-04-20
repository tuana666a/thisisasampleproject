package vn.parkngo.cloud.backend.controllers;

import com.tuana9a.spring.data.mongodb.Operator;
import com.tuana9a.spring.data.mongodb.Opts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
import vn.parkngo.cloud.backend.models.KVIP_QR;
import vn.parkngo.cloud.backend.models.ParkingStation;
import vn.parkngo.cloud.backend.models.VIP_QR;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.CreateVipQrRequest;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleVIP_QRRepository;
import vn.parkngo.cloud.backend.services.QueryExecutor;
import vn.parkngo.cloud.backend.services.SettingService;

import java.util.List;

import static java.util.Objects.isNull;

@RestController
@RequestMapping("/api")
@Validated
@Slf4j
public class ParkingStationVipQrController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired SimpleVIP_QRRepository simpleVIPQrRepository;
    private @Autowired SettingService settingService;

    @GetMapping("/parking-stations/{parkingStationId}/vip-qr-s")
    public ResponseEntity<BaseResponse<List<VIP_QR>>> find(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestParam(value = "q", required = false, defaultValue = "") List<String> queries,
            @RequestParam(value = "sort", required = false, defaultValue = "") List<String> sorts,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "regexOptions", required = false, defaultValue = "i") String regexOptions
    ) throws SafeException {

        Opts opts = new Opts();
        opts.regexOptions = regexOptions;

        List<VIP_QR> vipQrs = new QueryExecutor<>(mongoTemplate, VIP_QR.class)
                .opts(opts)
                .queries(queries)
                .sorts(sorts)
                .page(page).size(size)
                .addDropKey(KVIP_QR.parkingStationId)
                .addCriteriaPart(KVIP_QR.parkingStationId, Operator.EQ, parkingStationId)
                .find();
        return ResponseEntity.ok(BaseResponse.success(vipQrs));
    }

    @PostMapping("/parking-stations/{parkingStationId}/vip-qr")
    public ResponseEntity<BaseResponse<VIP_QR>> createOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @RequestBody CreateVipQrRequest body
    ) throws SafeException {
        ParkingStation parkingStation = simpleParkingStationRepository.findById(parkingStationId).orElseThrow(() -> new NotFoundException(NS.builder().parkingStations(parkingStationId)));
        String vipQrBaseUrl = settingService.get("vipQrBaseUrl");
        VIP_QR vipQr = new VIP_QR();
        String code = vipQr.getId();
        vipQr.setParkingStationId(parkingStationId);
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
        vipQr.setCode(code);
        vipQr.setContent(vipQrBaseUrl + code);
        vipQr.setCreatedAt(System.currentTimeMillis());

        vipQr.setStartAt(body.getStartAt());
        vipQr.setEndAt(body.getEndAt());
        vipQr.setIsDoubleCheck(body.getIsDoubleCheck());
        VIP_QR saved = mongoTemplate.save(vipQr);
        return ResponseEntity.ok(BaseResponse.success(saved));
    }

    @DeleteMapping("/parking-stations/{parkingStationId}/vip-qr-s/{vipQrId}")
    public ResponseEntity<BaseResponse<VIP_QR>> deleteOne(
            @PathVariable("parkingStationId") String parkingStationId,
            @PathVariable("vipQrId") String vipQrId
    ) throws SafeException {
        VIP_QR vipQr = mongoTemplate.findOne(new Query(
                Criteria.where(KVIP_QR.parkingStationId).is(parkingStationId).and(KVIP_QR.id).is(vipQrId)
        ), VIP_QR.class);
        if (isNull(vipQr)) throw new NotFoundException(NS.builder().parkingStations(parkingStationId).vipQrs(vipQrId));
        simpleVIPQrRepository.delete(vipQr);
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }
}
