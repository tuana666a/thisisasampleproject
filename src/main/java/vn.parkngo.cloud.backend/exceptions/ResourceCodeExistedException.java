package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.BaseResponseCode;
import lombok.Getter;

public class ResourceCodeExistedException extends SafeException {
    @Getter
    private final String code;

    public ResourceCodeExistedException(String code) {
        super("RESOURCE_CODE_EXISTED");
        this.code = code;
        this.errorCode = BaseResponseCode.RESOURCE_CODE_EXISTED;
    }
}
