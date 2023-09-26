package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.utils.AES;

public class AESTests {
    @Test
    public void encryptThenDecrypt() {
        AES aes = new AES();
        String secret = "???";
        String original = "xxx";
        String encrypted = aes.encrypt(original, secret);
        String decrypted = aes.decrypt(encrypted, secret);
        Assertions.assertNotEquals(original, encrypted);
        Assertions.assertEquals(original, decrypted);
    }
}
