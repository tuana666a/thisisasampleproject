package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.SystemAccount;

import java.util.Optional;

@Repository
public interface SimpleSystemAccountRepository extends SimpleRepository<SystemAccount, ObjectId> {
    boolean existsByUsername(String username);

    boolean existsByUsernameAndPassword(String username, String password);

    Optional<SystemAccount> findByUsername(String username);

    Optional<SystemAccount> findByUsernameAndPassword(String username, String password);

}
