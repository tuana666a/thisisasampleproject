package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.AccountHasPrivilege;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SimpleAccountHasPrivilegeRepository extends SimpleRepository<AccountHasPrivilege, ObjectId>, QuerydslPredicateExecutor<AccountHasPrivilege> {
    List<AccountHasPrivilege> findByAccountId(ObjectId accountId);
}
