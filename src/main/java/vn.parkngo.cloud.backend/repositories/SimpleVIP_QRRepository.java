package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.VIP_QR;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleVIP_QRRepository extends SimpleRepository<VIP_QR, ObjectId> {
}
