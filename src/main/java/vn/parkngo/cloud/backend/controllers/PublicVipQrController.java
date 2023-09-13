package vn.parkngo.cloud.backend.controllers;

import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.constants.QueueName;
import vn.parkngo.cloud.backend.constants.VIP_QRUsingStatus;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.VIP_QR;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.repositories.SimpleParkingStationRepository;
import vn.parkngo.cloud.backend.repositories.SimpleVIP_QRRepository;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

@RestController
@Validated
@RequestMapping("/api/public/vip-qr-s")
public class PublicVipQrController {
    private @Autowired SimpleVIP_QRRepository simpleVIPQrRepository;
    private @Autowired SimpleParkingStationRepository simpleParkingStationRepository;
    private @Autowired RabbitTemplate rabbitTemplate;

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<VIP_QR>> getById(@PathVariable("id") String id) throws SafeException {
        ObjectId objectId = ObjectIdUtils.force(id);
        VIP_QR vipQr = simpleVIPQrRepository.findById(objectId)
                .orElseThrow(() -> new NotFoundException(NS.create().vipQrs(id)));
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }

    @GetMapping("/{id}/confirm")
    public ResponseEntity<BaseResponse<?>> confirmById(@PathVariable("id") String id) throws SafeException {
        ObjectId objectId = ObjectIdUtils.force(id);
        VIP_QR vipQr = simpleVIPQrRepository.findById(objectId)
                .orElseThrow(() -> new NotFoundException(NS.create().vipQrs(id)));
        if (vipQr.getUsingStatus() == VIP_QRUsingStatus.USED) {
            return ResponseEntity.ok(BaseResponse.failed("qr code used"));
        }
        vipQr.setUsingStatus(VIP_QRUsingStatus.USED);
        vipQr.setUsedAt(System.currentTimeMillis());
        simpleVIPQrRepository.save(vipQr);
        rabbitTemplate.convertAndSend(QueueName.CREATE_PARKING_HISTORY_WHEN_VIP_QR_CONFIRMED, vipQr);
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }
}
