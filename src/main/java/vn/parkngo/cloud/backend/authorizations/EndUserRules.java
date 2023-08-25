package vn.parkngo.cloud.backend.authorizations;

import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.EndUserAccount;

public class EndUserRules {
    public static void requireLevel(EndUserAccount account, int level) throws SafeException {
        if (account.getLevel() < level) {
            throw new SafeException("require end user level " + level);
        }
    }

    public static void requireLevel1(EndUserAccount account) throws SafeException {
        requireLevel(account, 1);
    }
}
