package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.models.AccountHasPrivilege;

import java.util.List;

public class NeedAllPrivilegesException extends NeedPrivilegeException {
    public NeedAllPrivilegesException(List<AccountHasPrivilege> privileges) {
        super("NEED_ALL_PRIVILEGES", privileges);
    }

    public NeedAllPrivilegesException(AccountHasPrivilege... privileges) {
        super("NEED_ALL_PRIVILEGES", privileges);
    }
}
