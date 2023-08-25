package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.HeadquarterUserPreference;

@Repository
public interface SimpleHeadquarterUserPreferenceRepository extends SimpleRepository<HeadquarterUserPreference, ObjectId> {
}
