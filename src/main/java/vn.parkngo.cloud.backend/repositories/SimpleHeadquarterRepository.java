package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.Headquarter;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleHeadquarterRepository extends SimpleRepository<Headquarter, ObjectId>, QuerydslPredicateExecutor<Headquarter> {
    List<Headquarter> findByIdIn(List<ObjectId> ids);

    Optional<Headquarter> findByHeadquarterCode(String headquarterCode);

    boolean existsByHeadquarterCode(String headquarterCode);
}
