package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.ParkingStationSoftwareAccount;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SimpleParkingStationSoftwareAccountRepository extends SimpleRepository<ParkingStationSoftwareAccount, ObjectId> {
    Optional<ParkingStationSoftwareAccount> findByIdAndParkingStationId(ObjectId id, ObjectId parkingStationId);

    boolean existsByUsername(String username);

    Optional<ParkingStationSoftwareAccount> findByUsernameAndPasswordAndParkingStationId(String username, String hashedPassword, ObjectId parkingStationId);

    Optional<ParkingStationSoftwareAccount> findByUsernameAndPassword(String username, String hashedPassword);

    Optional<ParkingStationSoftwareAccount> findByUsername(String username);
}
