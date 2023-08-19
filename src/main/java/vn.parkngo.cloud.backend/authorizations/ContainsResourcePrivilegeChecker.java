package vn.parkngo.cloud.backend.authorizations;

import vn.parkngo.cloud.backend.models.AccountHasPrivilege;

import java.util.Objects;

public class ContainsResourcePrivilegeChecker {
    public static boolean isContains(Iterable<AccountHasPrivilege> ownPrivileges, AccountHasPrivilege target) {
        for (AccountHasPrivilege p : ownPrivileges) {
            if (Objects.equals(p.getPrivilegeCode(), target.getPrivilegeCode())) {
                if (p.getResource().contains(p.getResource())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isContains(Iterable<AccountHasPrivilege> ownPrivileges, String targetResource) {
        for (AccountHasPrivilege p : ownPrivileges) {
            if (p.getResource().contains(targetResource)) {
                return true;
            }
        }
        return false;
    }
}
