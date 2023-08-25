package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.payloads.BaseResponse;

@Getter
public class ExistedException extends SafeException {
    private final String id;

    public ExistedException(NS id) {
        this(id.build());
    }

    public ExistedException(String id) {
        super("EXISTED: " + id);
        this.errorCode = BaseResponseCode.EXISTED;
        this.id = id;
    }

    @Override
    public BaseResponse<?> toResponse() {
        return super.toResponse().error(this.id);
    }
}
