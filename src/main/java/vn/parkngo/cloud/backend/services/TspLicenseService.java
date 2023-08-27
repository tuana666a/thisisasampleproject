package vn.parkngo.cloud.backend.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.models.TspLicense;
import vn.parkngo.cloud.backend.payloads.TspLicensePayload;
import vn.parkngo.cloud.backend.utils.AES;

@Service
public class TspLicenseService {
    @Autowired
    private IAutoMapper autoMapper;

    public String activate(TspLicense tspLicense) throws AutoMapperException, JsonProcessingException {
        String json = new ObjectMapper().writeValueAsString(autoMapper.convert(tspLicense, TspLicensePayload.class));
        return new AES().encrypt(json, tspLicense.getSecret());
    }
}
