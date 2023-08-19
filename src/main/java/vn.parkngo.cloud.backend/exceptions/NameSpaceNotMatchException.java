package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.NotMatchResponse;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

public class NameSpaceNotMatchException extends SafeException {
    @Getter
    private final String input;

    @Getter
    private final List<String> desiredNameSpaces;

    public NameSpaceNotMatchException(String input, List<String> desiredNameSpaces) {
        super("NAMESPACE_NOT_MATCH");
        this.input = input;
        this.desiredNameSpaces = desiredNameSpaces;
        this.errorCode = 5003;
    }

    public NameSpaceNotMatchException(String input, String... desiredNameSpaces) {
        super("NAMESPACE_NOT_MATCH");
        this.input = input;
        this.desiredNameSpaces = Arrays.asList(desiredNameSpaces);
        this.errorCode = BaseResponseCode.NAMESPACE_NOT_MATCH;
    }

    @Override
    public BaseResponse<?> toResponse() {
        return super.toResponse().error(new NotMatchResponse(this.getInput(), this.getDesiredNameSpaces()));
    }
}
