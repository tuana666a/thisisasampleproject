package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserHasParkingBill;

@Repository
public interface SimpleEndUserHasParkingBillRepository extends SimpleRepository<EndUserHasParkingBill, String> {
    boolean existsByEndUserAccountIdAndParkingBillId(String endUserAccountId, String parkingBillId);
}
