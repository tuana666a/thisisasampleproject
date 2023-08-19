package vn.parkngo.cloud.backend.exceptions;

import vn.parkngo.cloud.backend.utils.AccountHasPrivilegeUtils;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class NeedPrivilegeException extends SafeException {
    private final List<AccountHasPrivilege> privileges;

    public NeedPrivilegeException(String message, List<AccountHasPrivilege> privileges) {
        super(message);
        this.privileges = privileges;
    }

    public NeedPrivilegeException(String message, AccountHasPrivilege... privileges) {
        super(message);
        this.privileges = Arrays.asList(privileges);
    }

    public List<AccountHasPrivilege> getPrivileges() {
        return privileges;
    }

    public List<String> getAsString() {
        return privileges.stream().map(AccountHasPrivilegeUtils::toPretty).collect(Collectors.toList());
    }
}
