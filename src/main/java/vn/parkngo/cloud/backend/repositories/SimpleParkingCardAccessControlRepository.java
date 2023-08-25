package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingCardAccessControl;

@Repository
public interface SimpleParkingCardAccessControlRepository extends SimpleRepository<ParkingCardAccessControl, ObjectId> {
    boolean existsByParkingCardIdAndParkingStationIdAndHeadquarterId(String parkingCardId, ObjectId parkingStationId, ObjectId headquarterId);

    boolean existsByParkingCardIdAndParkingStationId(String parkingCardId, ObjectId parkingStationId);

    boolean existsByParkingCardIdAndParkingStationCode(String parkingCardId, String parkingStationCode);

    boolean existsByParkingCardIdAndHeadquarterId(String parkingCardId, ObjectId headquarterId);

    boolean existsByParkingCardIdAndHeadquarterCode(String parkingCardId, String headquarterCode);

    boolean existsByParkingCardCodeAndParkingStationCode(String parkingCardCode, String parkingStationCode);

    boolean existsByParkingCardCodeAndParkingStationId(String parkingCardCode, ObjectId parkingStationId);
}
