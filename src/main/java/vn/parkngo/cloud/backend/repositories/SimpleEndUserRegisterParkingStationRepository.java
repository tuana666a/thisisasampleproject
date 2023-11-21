package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserRegisterParkingStation;

import java.util.List;

@Repository
public interface SimpleEndUserRegisterParkingStationRepository extends SimpleRepository<EndUserRegisterParkingStation, String> {
    List<EndUserRegisterParkingStation> findByEndUserAccountId(String endUserAccountId);

    boolean existsByEndUserAccountIdAndParkingStationId(String endUserAccountId, String parkingStationId);

    void deleteByEndUserAccountIdAndParkingStationId(String endUserAccountId, String parkingStationId);

    List<EndUserRegisterParkingStation> findByParkingStationId(String parkingStationId);
}
