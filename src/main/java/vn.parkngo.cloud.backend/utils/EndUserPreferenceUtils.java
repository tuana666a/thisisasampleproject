package vn.parkngo.cloud.backend.utils;

import vn.parkngo.cloud.backend.constants.AvailableLanguage;
import vn.parkngo.cloud.backend.models.EndUserAccountPreference;
import org.bson.types.ObjectId;

public class EndUserPreferenceUtils {
    public static EndUserAccountPreference create() {
        EndUserAccountPreference preference = new EndUserAccountPreference();
        preference.setLanguage(AvailableLanguage.VN);
        return preference;
    }

    public static EndUserAccountPreference createWithAccountId(ObjectId accountId) {
        EndUserAccountPreference preference = create();
        preference.setEndUserAccountId(accountId);
        return preference;
    }
}
