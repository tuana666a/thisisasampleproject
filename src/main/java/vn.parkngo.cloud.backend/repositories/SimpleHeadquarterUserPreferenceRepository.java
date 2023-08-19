package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.HeadquarterUserPreference;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleHeadquarterUserPreferenceRepository extends SimpleRepository<HeadquarterUserPreference, ObjectId> {
}
