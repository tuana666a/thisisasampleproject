package vn.parkngo.cloud.backend.services;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Random;

@Profile("!fake-otp-generator")
@Component
public class OtpGenerator implements IOtpGenerator {
    @Override
    public String gen(int length) {
        String numbers = "0123456789";
        int choiceLength = numbers.length();
        Random random = new Random();
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < length; i++) {
            char num = numbers.charAt(random.nextInt(choiceLength));
            otp.append(num);
        }
        return new String(otp);
    }
}
