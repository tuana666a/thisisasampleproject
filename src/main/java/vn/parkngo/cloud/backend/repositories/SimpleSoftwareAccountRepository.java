package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.SoftwareAccount;

import java.util.Optional;

@Repository
public interface SimpleSoftwareAccountRepository extends SimpleRepository<SoftwareAccount, ObjectId> {
    Optional<SoftwareAccount> findByIdAndParkingStationId(ObjectId id, ObjectId parkingStationId);

    boolean existsByUsername(String username);

    Optional<SoftwareAccount> findByUsernameAndPasswordAndParkingStationId(String username, String hashedPassword, ObjectId parkingStationId);

    Optional<SoftwareAccount> findByUsernameAndPassword(String username, String hashedPassword);

    Optional<SoftwareAccount> findByUsername(String username);
}
