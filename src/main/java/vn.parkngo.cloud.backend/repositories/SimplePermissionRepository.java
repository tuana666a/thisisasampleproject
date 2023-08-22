package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.Permission;
import org.bson.types.ObjectId;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SimplePermissionRepository extends SimpleRepository<Permission, ObjectId>, QuerydslPredicateExecutor<Permission> {
    List<Permission> findByAccountId(ObjectId accountId);
}
