package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.HeadquarterManageHeadquarter;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleHeadquarterManageHeadquarterRepository extends SimpleRepository<HeadquarterManageHeadquarter, String> {
    List<HeadquarterManageHeadquarter> findByRootId(String rootId);

    Optional<HeadquarterManageHeadquarter> findByIdAndRootId(String id, String rootId);

    Optional<HeadquarterManageHeadquarter> findByRootIdAndChildId(String rootId, String childId);

    boolean existsByRootIdAndChildId(String rootId, String childId);

    List<HeadquarterManageHeadquarter> findByChildId(String childId);
}
