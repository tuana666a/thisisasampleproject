package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingCardAccessControl;

@Repository
public interface SimpleParkingCardAccessControlRepository extends SimpleRepository<ParkingCardAccessControl, String> {
    boolean existsByParkingCardIdAndParkingStationIdAndHeadquarterId(String parkingCardId, String parkingStationId, String headquarterId);

    boolean existsByParkingCardIdAndParkingStationId(String parkingCardId, String parkingStationId);

    boolean existsByParkingCardIdAndParkingStationCode(String parkingCardId, String parkingStationCode);

    boolean existsByParkingCardIdAndHeadquarterId(String parkingCardId, String headquarterId);

    boolean existsByParkingCardIdAndHeadquarterCode(String parkingCardId, String headquarterCode);

    boolean existsByParkingCardCodeAndParkingStationCode(String parkingCardCode, String parkingStationCode);

    boolean existsByParkingCardCodeAndParkingStationId(String parkingCardCode, String parkingStationId);
}
