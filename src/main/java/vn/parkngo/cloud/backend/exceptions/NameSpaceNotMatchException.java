package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import vn.parkngo.cloud.backend.payloads.NotMatch;

import java.util.Arrays;
import java.util.List;

@Getter
public class NameSpaceNotMatchException extends SafeException {
    private final String input;

    @Getter
    private final List<String> desiredNameSpaces;

    public NameSpaceNotMatchException(String input, List<String> desiredNameSpaces) {
        super("NAMESPACE_NOT_MATCH " + input + " != " + desiredNameSpaces);
        this.input = input;
        this.desiredNameSpaces = desiredNameSpaces;
        this.errorCode = BaseResponseCode.NAMESPACE_NOT_MATCH;
        this.data = new NotMatch(input, desiredNameSpaces);
    }

    public NameSpaceNotMatchException(String input, String... desiredNameSpaces) {
        this(input, Arrays.asList(desiredNameSpaces));
    }
}
