package vn.parkngo.cloud.backend.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.models.TspLicense;
import vn.parkngo.cloud.backend.payloads.TspLicensePayload;
import vn.parkngo.cloud.backend.utils.AES;
import vn.parkngo.cloud.backend.utils.JsonUtils;

@Service
public class TspLicenseService {

    public static String activate(TspLicense tspLicense) throws JsonProcessingException {
        TspLicensePayload payload = new TspLicensePayload();
        BeanUtils.copyProperties(tspLicense, payload);
        String json = JsonUtils.toJson(payload);
        assert tspLicense.getSecret() != null;
        return new AES().encrypt(json, tspLicense.getSecret());
    }
}
