package vn.parkngo.cloud.backend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.InvalidAuthenticationPrincipleException;
import vn.parkngo.cloud.backend.payloads.Authentication;

public class AuthenticationPrincipleTests {
    @Test
    public void test() throws InvalidAuthenticationPrincipleException {
        Authentication origin = Authentication.create().nameSpace(NS.create().endUsers().build()).accountId("12341234");
        Authentication parsed = Authentication.parse(origin.toToken());
        Assertions.assertEquals(parsed.nameSpaceType(), origin.nameSpaceType());
        Assertions.assertEquals(parsed.nameSpace(), origin.nameSpace());
        Assertions.assertEquals(parsed.accountId(), origin.accountId());
    }

    @Test
    public void missingParts() {
        Assertions.assertThrows(InvalidAuthenticationPrincipleException.class, () -> {
            Authentication parsed = Authentication.parse("headquarters/1234::1234");
        });
    }
}
