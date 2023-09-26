package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.utils.JSUtils;

public class JSUtilsTests {
    @Test
    public void test1() {
        Assertions.assertNull(JSUtils.correctString(""));
        Assertions.assertNull(JSUtils.correctString("null"));
        Assertions.assertNull(JSUtils.correctString("undefined"));
        Assertions.assertNull(JSUtils.correctString(null));
    }
}
