package vn.parkngo.cloud.backend;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.BadAuthException;
import vn.parkngo.cloud.backend.security.Principal;

public class PrincipalTests {
    @Test
    public void test() throws BadAuthException, JsonProcessingException {
        Principal origin = new Principal();
        origin.setAccountNameSpace(NS.builder().endUsers().build());
        origin.setAccountId("12341234");
        Principal parsed = Principal.parse(origin.toJson());
        Assertions.assertEquals(parsed.getAccountNameSpaceType(), origin.getAccountNameSpaceType());
        Assertions.assertEquals(parsed.getAccountNameSpace(), origin.getAccountNameSpace());
        Assertions.assertEquals(parsed.getAccountId(), origin.getAccountId());
    }

    @Test
    public void missingParts() {
        Assertions.assertThrows(BadAuthException.class, () -> {
            Principal parsed = Principal.parse("{\"nameSpace\":\"headquarters/1234\",\"accountId\":1234");
        });
    }

    @Test
    public void lengthAfterSplit() {
        Assertions.assertEquals("hello".split("\\s+").length, 1);
        Assertions.assertEquals("JWT hello".split("\\s+").length, 2);
        Assertions.assertEquals("JWT  hello".split("\\s+").length, 2);
    }
}
