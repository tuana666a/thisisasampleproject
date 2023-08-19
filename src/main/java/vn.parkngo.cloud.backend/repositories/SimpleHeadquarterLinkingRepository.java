package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.HeadquarterLinking;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleHeadquarterLinkingRepository extends SimpleRepository<HeadquarterLinking, ObjectId> {
    boolean existsById1AndId2(ObjectId id1, ObjectId id2);

    Optional<HeadquarterLinking> findByIdAndId1(ObjectId id, ObjectId id1);

    Optional<HeadquarterLinking> findByIdAndId2(ObjectId id, ObjectId id2);

    Optional<HeadquarterLinking> findById1AndId2(ObjectId id1, ObjectId id2);

    List<HeadquarterLinking> findById1(ObjectId id1);

    List<HeadquarterLinking> findById2(ObjectId id2);
}
