package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.MapTspUserVehicle_EndUserAccount;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleMapTspUserVehicle_EndUserAccountRepository extends SimpleRepository<MapTspUserVehicle_EndUserAccount, ObjectId> {
}
