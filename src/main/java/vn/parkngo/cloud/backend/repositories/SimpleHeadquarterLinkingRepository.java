package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.HeadquarterLinking;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleHeadquarterLinkingRepository extends SimpleRepository<HeadquarterLinking, String> {
    boolean existsById1AndId2(String id1, String id2);

    Optional<HeadquarterLinking> findByIdAndId1(String id, String id1);

    Optional<HeadquarterLinking> findByIdAndId2(String id, String id2);

    Optional<HeadquarterLinking> findById1AndId2(String id1, String id2);

    List<HeadquarterLinking> findById1(String id1);

    List<HeadquarterLinking> findById2(String id2);
}
