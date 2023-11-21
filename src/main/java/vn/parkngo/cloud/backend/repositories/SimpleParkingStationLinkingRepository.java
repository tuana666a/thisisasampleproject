package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingStationLinkingRepository extends SimpleRepository<ParkingStationLinking, String> {
    boolean existsById1AndId2(String id1, String id2);

    Optional<ParkingStationLinking> findById1AndId2(String id1, String id2);

    Optional<ParkingStationLinking> findByIdAndId1(String id, String id1);

    Optional<ParkingStationLinking> findByIdAndId2(String id, String id2);

    List<ParkingStationLinking> findById1(String id1);

    List<ParkingStationLinking> findById2(String id2);

}
