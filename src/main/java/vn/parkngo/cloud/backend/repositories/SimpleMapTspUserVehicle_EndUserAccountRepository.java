package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.MapTspUserVehicle_EndUserAccount;

@Repository
public interface SimpleMapTspUserVehicle_EndUserAccountRepository extends SimpleRepository<MapTspUserVehicle_EndUserAccount, ObjectId> {
}
