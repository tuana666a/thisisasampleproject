package vn.parkngo.cloud.backend.repositories;

import org.springframework.stereotype.Repository;
import vn.parkngo.cloud.backend.models.TspLicense;

@Repository
public interface SimpleTspLicenseRepository extends SimpleRepository<TspLicense, String> {
}
