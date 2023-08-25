package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.VIP_QR;

@Repository
public interface SimpleVIP_QRRepository extends SimpleRepository<VIP_QR, ObjectId> {
}
