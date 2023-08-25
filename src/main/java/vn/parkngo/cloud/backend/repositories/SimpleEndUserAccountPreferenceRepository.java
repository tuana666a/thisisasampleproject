package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserAccountPreference;

import java.util.Optional;

@Repository
public interface SimpleEndUserAccountPreferenceRepository extends SimpleRepository<EndUserAccountPreference, ObjectId> {
    Optional<EndUserAccountPreference> findByEndUserAccountId(ObjectId endUserAccountId);
}
