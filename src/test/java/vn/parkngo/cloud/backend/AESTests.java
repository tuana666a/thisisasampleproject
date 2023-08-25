package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.utils.AES;

public class AESTests {
    @Test
    public void test() {
        final String secretKey = "iloveyou";
        AES aes = new AES();

        String originalString = "iloveyoutoo";
        String encryptedString = aes.encrypt(originalString, secretKey);
        String decryptedString = aes.decrypt(encryptedString, secretKey);

        System.out.println(originalString);
        System.out.println(encryptedString);
        System.out.println(decryptedString);
        Assertions.assertEquals(originalString, decryptedString);
    }
}
