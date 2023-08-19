package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.constants.NS;
import lombok.Getter;

public class NotFoundException extends SafeException {
    @Getter
    private String id;

    public NotFoundException(String id) {
        super("NOT_FOUND: " + id);
        this.id = id;
    }

    public NotFoundException(NS id) {
        this(id.build());
    }
}
