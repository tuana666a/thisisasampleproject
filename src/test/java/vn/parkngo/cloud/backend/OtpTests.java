package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.services.FakeOtpGenerator;
import vn.parkngo.cloud.backend.services.OtpGenerator;

public class OtpTests {
    @Test
    public void shouldBeOnlyOnes() {
        Assertions.assertEquals("1111", new FakeOtpGenerator().gen(4));
    }

    @Test
    public void shouldContainOnlyNumbers() {
        Assertions.assertEquals("1111", new FakeOtpGenerator().gen(4));
        Assertions.assertTrue(new OtpGenerator().gen(10).matches("[0-9]{10}"));
    }
}
