package vn.parkngo.cloud.backend.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.Permission;

@Repository
public interface SimplePermissionRepository extends SimpleRepository<Permission, ObjectId> {
}
