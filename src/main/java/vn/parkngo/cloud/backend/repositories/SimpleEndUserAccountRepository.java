package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.EndUserAccount;

import java.util.Optional;

@Repository
public interface SimpleEndUserAccountRepository extends SimpleRepository<EndUserAccount, String> {
    boolean existsByUsername(String username);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    Optional<EndUserAccount> findByPhoneNumber(String phoneNumber);
}
