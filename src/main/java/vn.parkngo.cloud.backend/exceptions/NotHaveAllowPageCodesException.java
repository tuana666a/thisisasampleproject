package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

public class NotHaveAllowPageCodesException extends SafeException {
    @Getter
    private final String accountId;

    public NotHaveAllowPageCodesException(String accountId) {
        super("NOT_HAVE_ALLOW_PAGE_CODES");
        this.accountId = accountId;
        this.errorCode = 5005;
    }
}
