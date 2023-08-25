package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.BaseResponseCode;

@Getter
public class ResourceCodeExistedException extends SafeException {
    private final String code;

    public ResourceCodeExistedException(String code) {
        super("RESOURCE_CODE_EXISTED");
        this.code = code;
        this.errorCode = BaseResponseCode.RESOURCE_CODE_EXISTED;
    }
}
