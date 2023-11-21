package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.Headquarter;

@Repository
public interface SimpleHeadquarterRepository extends SimpleRepository<Headquarter, String> {
}
