package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;
import vn.parkngo.cloud.backend.constants.NS;

@Getter
public class NotFoundException extends SafeException {
    private final String id;

    public NotFoundException(String id) {
        super("NOT_FOUND: " + id);
        this.id = id;
    }

    public NotFoundException(NS id) {
        this(id.build());
    }
}
