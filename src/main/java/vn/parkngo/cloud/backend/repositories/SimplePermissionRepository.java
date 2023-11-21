package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.Permission;

import java.util.List;

@Repository
public interface SimplePermissionRepository extends SimpleRepository<Permission, ObjectId> {
    List<Permission> findByAccountId(ObjectId accountId);
}
