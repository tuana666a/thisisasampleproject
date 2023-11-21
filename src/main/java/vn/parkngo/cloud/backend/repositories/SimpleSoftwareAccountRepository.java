package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.SoftwareAccount;

import java.util.Optional;

@Repository
public interface SimpleSoftwareAccountRepository extends SimpleRepository<SoftwareAccount, String> {
    Optional<SoftwareAccount> findByIdAndParkingStationId(String id, String parkingStationId);

    boolean existsByUsername(String username);

    Optional<SoftwareAccount> findByUsernameAndPasswordAndParkingStationId(String username, String hashedPassword, String parkingStationId);

    Optional<SoftwareAccount> findByUsernameAndPassword(String username, String hashedPassword);

    Optional<SoftwareAccount> findByUsername(String username);
}
