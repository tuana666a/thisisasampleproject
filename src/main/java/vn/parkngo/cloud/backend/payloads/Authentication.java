package vn.parkngo.cloud.backend.payloads;

import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.InvalidAuthenticationPrincipleException;
import vn.parkngo.cloud.backend.exceptions.NameSpaceNotMatchException;
import vn.parkngo.cloud.backend.utils.JSUtils;

import java.util.Objects;

public class Authentication {
    public static final String DEFAULT_DELIMITER = "::";
    private String nameSpaceType;
    private String nameSpace;
    private String accountId;

    private Authentication() {
    }

    public static Authentication create() {
        return new Authentication();
    }

    public static void assertNameSpace(Authentication authentication, String desired) throws NameSpaceNotMatchException {
        String nameSpace = authentication.nameSpace();
        if (!Objects.equals(nameSpace, desired)) {
            throw new NameSpaceNotMatchException(nameSpace, desired);
        }
    }

    public static void assertNameSpace(Authentication authentication, NS desired) throws NameSpaceNotMatchException {
        assertNameSpace(authentication, desired.build());
    }

    public static Authentication parse(String input) throws InvalidAuthenticationPrincipleException {
        if (input == null) throw new InvalidAuthenticationPrincipleException(null);
        if (!input.matches(".*::.*::.*")) throw new InvalidAuthenticationPrincipleException(input);
        String[] parts = input.split(DEFAULT_DELIMITER);
        return new Authentication()
                .nameSpaceType(JSUtils.correctString(parts[0]))
                .nameSpace(JSUtils.correctString(parts[1]))
                .accountId(JSUtils.correctString(parts[2]));
    }

    public Authentication nameSpaceType(String nameSpaceType) {
        this.nameSpaceType = nameSpaceType;
        return this;
    }

    public Authentication nameSpace(String nameSpace) {
        this.nameSpace = nameSpace;
        return this;
    }

    public Authentication accountId(String accountId) {
        this.accountId = accountId;
        return this;
    }

    public String nameSpaceType() {
        return this.nameSpaceType;
    }

    public String nameSpace() {
        return this.nameSpace;
    }

    public String accountId() {
        return this.accountId;
    }

    @Override
    public String toString() {
        return this.toToken();
    }

    public String toToken() {
        return String.join(DEFAULT_DELIMITER, nameSpaceType, nameSpace, accountId);
    }
}
