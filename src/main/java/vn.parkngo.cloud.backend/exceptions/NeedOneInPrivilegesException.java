package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.models.AccountHasPrivilege;

import java.util.List;

public class NeedOneInPrivilegesException extends NeedPrivilegeException {
    public NeedOneInPrivilegesException(List<AccountHasPrivilege> privileges) {
        super("NEED_ONE_IN_PRIVILEGES", privileges);
    }

    public NeedOneInPrivilegesException(AccountHasPrivilege... privileges) {
        super("NEED_ONE_IN_PRIVILEGES", privileges);
    }
}
