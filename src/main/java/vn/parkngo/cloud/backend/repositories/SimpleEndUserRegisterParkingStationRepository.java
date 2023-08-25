package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserRegisterParkingStation;

import java.util.List;

@Repository
public interface SimpleEndUserRegisterParkingStationRepository extends SimpleRepository<EndUserRegisterParkingStation, ObjectId> {
    List<EndUserRegisterParkingStation> findByEndUserAccountId(ObjectId endUserAccountId);

    boolean existsByEndUserAccountIdAndParkingStationId(ObjectId endUserAccountId, ObjectId parkingStationId);

    void deleteByEndUserAccountIdAndParkingStationId(ObjectId endUserAccountId, ObjectId parkingStationId);

    List<EndUserRegisterParkingStation> findByParkingStationId(ObjectId parkingStationId);
}
