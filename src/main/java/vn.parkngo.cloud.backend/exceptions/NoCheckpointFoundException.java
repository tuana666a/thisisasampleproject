package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

public class NoCheckpointFoundException extends SafeException {
    @Getter
    private final String id;

    public NoCheckpointFoundException(String id) {
        super("NO_CHECKPOINT_FOUND");
        this.id = id;
    }
}
