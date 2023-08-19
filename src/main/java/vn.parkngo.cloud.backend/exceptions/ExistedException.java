package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import vn.parkngo.cloud.backend.constants.NS;
import lombok.Getter;

public class ExistedException extends SafeException {
    @Getter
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
