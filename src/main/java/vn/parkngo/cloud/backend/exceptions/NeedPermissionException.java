package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Getter
public class NeedPermissionException extends SafeException {
    public NeedPermissionException(String message) {
        super(message);
    }
}
