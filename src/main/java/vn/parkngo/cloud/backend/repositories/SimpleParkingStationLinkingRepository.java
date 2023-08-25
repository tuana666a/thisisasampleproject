package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.ParkingStationLinking;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleParkingStationLinkingRepository extends SimpleRepository<ParkingStationLinking, ObjectId>, QuerydslPredicateExecutor<ParkingStationLinking> {
    boolean existsById1AndId2(ObjectId id1, ObjectId id2);

    Optional<ParkingStationLinking> findById1AndId2(ObjectId id1, ObjectId id2);

    Optional<ParkingStationLinking> findByIdAndId1(ObjectId id, ObjectId id1);

    Optional<ParkingStationLinking> findByIdAndId2(ObjectId id, ObjectId id2);

    List<ParkingStationLinking> findById1(ObjectId id1);

    List<ParkingStationLinking> findById2(ObjectId id2);

}
