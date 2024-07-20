package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.services.AuthService;

public class OtpTests {
    @Test
    public void t() {
        Assertions.assertEquals("1111", AuthService.generateOTP(4));
    }
}
