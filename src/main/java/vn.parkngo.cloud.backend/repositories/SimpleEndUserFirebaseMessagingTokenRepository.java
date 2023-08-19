package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.EndUserFirebaseMessagingToken;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SimpleEndUserFirebaseMessagingTokenRepository extends SimpleRepository<EndUserFirebaseMessagingToken, ObjectId> {
    List<EndUserFirebaseMessagingToken> findByEndUserAccountId(ObjectId accountId);

    boolean existsByToken(String token);

    boolean existsByEndUserAccountIdAndToken(ObjectId endUserAccountId, String token);
}
