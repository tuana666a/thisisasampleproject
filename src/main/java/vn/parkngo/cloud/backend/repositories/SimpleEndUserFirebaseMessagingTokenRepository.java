package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserFirebaseMessagingToken;

import java.util.List;

@Repository
public interface SimpleEndUserFirebaseMessagingTokenRepository extends SimpleRepository<EndUserFirebaseMessagingToken, String> {
    List<EndUserFirebaseMessagingToken> findByEndUserAccountId(String accountId);

    boolean existsByToken(String token);

    boolean existsByEndUserAccountIdAndToken(String endUserAccountId, String token);
}
