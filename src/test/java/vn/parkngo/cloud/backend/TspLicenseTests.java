package vn.parkngo.cloud.backend;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.models.TspLicense;
import vn.parkngo.cloud.backend.services.TspLicenseService;

public class TspLicenseTests {
    @Test
    public void shouldBeOk() throws JsonProcessingException {
        TspLicense license = new TspLicense();
        license.setType("string");
        license.setCustomer("techpro");
        license.setCompany_name("techpro");
        license.setPhone_number("string");
        license.setComputer_name("string");
        license.setSecret("fack");
        String secret = TspLicenseService.activate(license);
        System.out.println(secret);
    }
}
