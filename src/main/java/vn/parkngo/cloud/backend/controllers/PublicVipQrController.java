package vn.parkngo.cloud.backend.controllers;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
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

import static java.util.Objects.isNull;

@RestController
@Validated
@RequestMapping("/api")
public class PublicVipQrController {
    private @Autowired MongoTemplate mongoTemplate;
    private @Autowired RabbitTemplate rabbitTemplate;

    @GetMapping("/public/vip-qr-s/{id}")
    public ResponseEntity<BaseResponse<VIP_QR>> getById(@PathVariable("id") String id) throws SafeException {
        VIP_QR vipQr = mongoTemplate.findById(id, VIP_QR.class);
        if (isNull(vipQr)) throw new NotFoundException(NS.builder().vipQrs(id));
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }

    @GetMapping("/public/vip-qr-s/{id}/confirm")
    public ResponseEntity<BaseResponse<?>> confirmById(@PathVariable("id") String id) throws SafeException {
        VIP_QR vipQr = mongoTemplate.findById(id, VIP_QR.class);
        if (isNull(vipQr)) throw new NotFoundException(NS.builder().vipQrs(id));
        if (vipQr.getUsingStatus() == VIP_QRUsingStatus.USED) {
            return ResponseEntity.ok(BaseResponse.failed("qr code used"));
        }
        vipQr.setUsingStatus(VIP_QRUsingStatus.USED);
        vipQr.setUsedAt(System.currentTimeMillis());
        mongoTemplate.save(vipQr);
        rabbitTemplate.convertAndSend(QueueName.CREATE_PARKING_HISTORY_WHEN_VIP_QR_CONFIRMED, vipQr);
        return ResponseEntity.ok(BaseResponse.success(vipQr));
    }
}
