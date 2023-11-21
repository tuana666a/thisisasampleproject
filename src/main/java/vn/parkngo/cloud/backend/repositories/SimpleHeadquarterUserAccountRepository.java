package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.HeadquarterUserAccount;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleHeadquarterUserAccountRepository extends SimpleRepository<HeadquarterUserAccount, String> {
    Optional<HeadquarterUserAccount> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndPassword(String username, String password);

    Optional<HeadquarterUserAccount> findByUsernameAndPassword(String username, String password);

    List<HeadquarterUserAccount> findByHeadquarterId(String headquarterId);

    Optional<HeadquarterUserAccount> findByHeadquarterIdAndId(String headquarterId, String accountId);
}
