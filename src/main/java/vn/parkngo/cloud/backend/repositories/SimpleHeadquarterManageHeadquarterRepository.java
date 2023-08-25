package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.HeadquarterManageHeadquarter;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleHeadquarterManageHeadquarterRepository extends SimpleRepository<HeadquarterManageHeadquarter, ObjectId> {
    List<HeadquarterManageHeadquarter> findByRootId(ObjectId rootId);

    Optional<HeadquarterManageHeadquarter> findByIdAndRootId(ObjectId id, ObjectId rootId);

    Optional<HeadquarterManageHeadquarter> findByRootIdAndChildId(ObjectId rootId, ObjectId childId);

    boolean existsByRootIdAndChildId(ObjectId rootId, ObjectId childId);

    List<HeadquarterManageHeadquarter> findByChildId(ObjectId childId);
}
