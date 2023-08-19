package vn.parkngo.cloud.backend.repositories;

import vn.parkngo.cloud.backend.models.TspLicense;
import org.springframework.stereotype.Repository;

@Repository
public interface SimpleTspLicenseRepository extends SimpleRepository<TspLicense, String> {
}
