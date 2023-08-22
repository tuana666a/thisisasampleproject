package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public class NeedPermissionException extends SafeException {
    private final List<String> list;

    public NeedPermissionException(String message, List<String> list) {
        super(message);
        this.list = list;
    }

    public NeedPermissionException(String message, String... list) {
        super(message);
        this.list = Arrays.asList(list);
    }
}
