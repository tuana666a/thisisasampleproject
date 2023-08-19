package vn.parkngo.cloud.backend.utils;

import vn.parkngo.cloud.backend.payloads.Authentication;
import vn.parkngo.cloud.backend.exceptions.ForbiddenException;
import vn.parkngo.cloud.backend.models.AccountHasPrivilege;

public class AccountHasPrivilegeUtils {
    public static String DEFAULT_DELIMITER = "::";

    public static AccountHasPrivilege format(AccountHasPrivilege privilege) {
        AccountHasPrivilege outputPrivilege = new AccountHasPrivilege();

        outputPrivilege.setId(privilege.getId());
        outputPrivilege.setAccountNameSpace(privilege.getAccountNameSpace());
        outputPrivilege.setAccountId(privilege.getAccountId());
        outputPrivilege.setPrivilegeCode(privilege.getPrivilegeCode());
        outputPrivilege.setResourceType(privilege.getResourceType());
        outputPrivilege.setResource(privilege.getResource());

        outputPrivilege.setCreatedAt(privilege.getCreatedAt());
        outputPrivilege.setCreatedBy(privilege.getCreatedBy());
        outputPrivilege.setUpdatedAt(privilege.getUpdatedAt());
        outputPrivilege.setUpdatedBy(privilege.getUpdatedBy());

        outputPrivilege.setAccountType(JSUtils.correctString(outputPrivilege.getAccountNameSpace()));
        outputPrivilege.setResource(JSUtils.correctString(outputPrivilege.getResource()));

        return outputPrivilege;
    }

    public static String toPretty(AccountHasPrivilege privilege) {
        return String.join(DEFAULT_DELIMITER, privilege.getAccountNameSpace(), String.valueOf(privilege.getPrivilegeCode()), privilege.getResource());
    }

    public static AccountHasPrivilege fromSecurityContext() throws ForbiddenException {
        Authentication authentication = SecurityContextUtils.getAuthentication();
        AccountHasPrivilege a = new AccountHasPrivilege();
        a.setAccountId(authentication.accountId());
        a.setAccountNameSpace(authentication.nameSpace());
        return a;
    }
}
