package vn.parkngo.cloud.backend;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.BadAuthException;
import vn.parkngo.cloud.backend.security.Authentication;

public class AuthenticationTests {
    @Test
    public void test() throws BadAuthException, JsonProcessingException {
        Authentication origin = new Authentication();
        origin.setNameSpace(NS.create().endUsers());
        origin.setAccountId("12341234");
        Authentication parsed = Authentication.parse(origin.toJson());
        Assertions.assertEquals(parsed.getNameSpaceType(), origin.getNameSpaceType());
        Assertions.assertEquals(parsed.getNameSpace(), origin.getNameSpace());
        Assertions.assertEquals(parsed.getAccountId(), origin.getAccountId());
    }

    @Test
    public void missingParts() {
        Assertions.assertThrows(BadAuthException.class, () -> {
            Authentication parsed = Authentication.parse("{\"nameSpace\":\"headquarters/1234\",\"accountId\":1234");
        });
    }

    @Test
    public void lengthAfterSplit() {
        Assertions.assertEquals("hello".split("\\s+").length, 1);
        Assertions.assertEquals("JWT hello".split("\\s+").length, 2);
        Assertions.assertEquals("JWT  hello".split("\\s+").length, 2);
    }
}
