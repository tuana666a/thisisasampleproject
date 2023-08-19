package vn.parkngo.cloud.backend.authorizations;

import vn.parkngo.cloud.backend.models.AccountHasPrivilege;

public class MatchRegexResourcePrivilegeChecker {
    public static boolean isContains(Iterable<AccountHasPrivilege> ownPrivileges, AccountHasPrivilege target) {
        for (AccountHasPrivilege o : ownPrivileges) {
            if (target.getPrivilegeCode().matches(o.getPrivilegeCode())) {
                if (target.getResource().matches(o.getResource())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isContains(Iterable<AccountHasPrivilege> ownPrivileges, String targetResource) {
        for (AccountHasPrivilege o : ownPrivileges) {
            if (targetResource.matches(o.getResource())) {
                return true;
            }
        }
        return false;
    }
}
