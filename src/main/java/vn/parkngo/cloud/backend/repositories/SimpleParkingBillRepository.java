package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingBill;

@Repository
public interface SimpleParkingBillRepository extends SimpleRepository<ParkingBill, String> {
}
