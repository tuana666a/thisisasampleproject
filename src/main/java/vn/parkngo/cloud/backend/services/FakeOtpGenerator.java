package vn.parkngo.cloud.backend.services;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("fake-otp-generator")
@Component
public class FakeOtpGenerator implements IOtpGenerator {
    @Override
    public String gen(int length) {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < length; i++) {
            char num = '1';
            otp.append(num);
        }
        return new String(otp);
    }
}
