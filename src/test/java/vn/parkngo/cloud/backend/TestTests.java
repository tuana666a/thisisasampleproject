package vn.parkngo.cloud.backend;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.utils.AES;

import java.util.Date;

public class TestTests {
    //    @Test
    public void splitEmptyString() {
        Assertions.assertArrayEquals("".split(","), new String[]{});
    }

    //    @Test
    public void testZeroExpiredAt() {
        String token = JWT.create()
                .withIssuedAt(new Date())
                .withSubject(Authentication.create()
                        .nameSpace(NS.create().endUsers().build())
                        .accountId("account.getId().toString()")
                        .toToken())
                .withExpiresAt(new Date((new Date()).getTime() - 100000))
                .sign(Algorithm.HMAC512("config.JWT_SECRET"));
        System.out.println(token);
        String subject = JWT.decode(token).getSubject();
        System.out.println(subject);
    }

    //    @Test
    public void testDecryptTspLicenseToken() {
        String token = "D6WTGT8tufgUI+yytM/dtJtiyYuoDsa1YItzdwH5HhjmOd2pilW7ViBmJ8gO0R4Xb+6ZTYa77K6Zb4QWraIrHlTM7xnWhFdF1gtkz13okauki1ORsEc5FH8QQnnJlPT5tb8BtHE0QAGcor270dIos0ldb1uwY6oyDKD+unAIplGAjVhu6XxXyHw+5705vgGgSzEf+FNmMEPJaArdfxAUQPyIwZShQEmG2d+zsx9tVcg=";
        final String secretKey = "string";
        String decryptedString = new AES().decrypt(token, secretKey);
        System.out.println(decryptedString);
    }

    @Test
    public void testRegexContains() {
        Assertions.assertTrue(NS.create().headquarters("1234").endUsers("1234").build().matches("headquarters/1234/.*"));
        Assertions.assertTrue(NS.create().headquarters("1234").parkingStations("1234").parkingCards("12341234").build().matches("headquarters/1234/.*"));
        Assertions.assertTrue(NS.create().headquarters("1234").parkingStations("1234").parkingCards("12341234").build().matches("headquarters/.*"));
        Assertions.assertTrue(NS.create().headquarters("1234").parkingStations("1234").parkingCards("12341234").build().matches("headquarters/.*/parking-stations/.*"));
        Assertions.assertTrue(NS.create().headquarters("1234").parkingStations("1234").parkingCards("12341234").build().matches("headquarters/1234/parking-stations/.*"));
        Assertions.assertFalse(NS.create().headquarters("1234").parkingStations("1234").parkingCards("12341234").build().matches("headquarters/4321/parking-stations/.*"));
        Assertions.assertTrue(NS.create().headquarters("1234").parkingStations("1234").parkingCards("12341234").build().matches(".*/parking-cards/.*"));
        Assertions.assertFalse(NS.create().headquarters("1234").parkingStations("1234").endUsers("12341234").build().matches(".*/parking-cards/.*"));
    }

}
