package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.EndUserAccount;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimpleEndUserAccountRepository extends SimpleRepository<EndUserAccount, ObjectId>, QuerydslPredicateExecutor<EndUserAccount> {
    Optional<EndUserAccount> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndPassword(String username, String password);

    Optional<EndUserAccount> findByUsernameAndPassword(String username, String password);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    Optional<EndUserAccount> findByPhoneNumberAndPassword(String phoneNumber, String hashedPassword);

    Optional<EndUserAccount> findByEmailAndPassword(String email, String hashedPassword);

    List<EndUserAccount> findByHeadquarterId(ObjectId headquarterId);

    Optional<EndUserAccount> findByIdAndHeadquarterId(ObjectId id, ObjectId headquarterId);

    Optional<EndUserAccount> findByPhoneNumber(String phoneNumber);

    Optional<EndUserAccount> findByEmail(String email);
}
