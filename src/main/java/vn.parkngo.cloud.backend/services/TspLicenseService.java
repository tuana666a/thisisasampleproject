package vn.parkngo.cloud.backend.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import vn.parkngo.cloud.backend.payloads.TspLicensePayload;
import vn.parkngo.cloud.backend.utils.AES;
import vn.parkngo.cloud.backend.models.TspLicense;
import com.tuana9a.automapperjava.exceptions.AutoMapperException;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TspLicenseService {
    @Autowired
    private AutoMapper autoMapper;

    public String activate(TspLicense tspLicense) throws AutoMapperException, JsonProcessingException {
        String json = new ObjectMapper().writeValueAsString(autoMapper.convert(tspLicense, TspLicensePayload.class));
        return new AES().encrypt(json, tspLicense.getSecret());
    }
}
