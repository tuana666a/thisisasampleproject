package vn.parkngo.cloud.backend.utils;

import vn.parkngo.cloud.backend.constants.AvailableLanguage;
import vn.parkngo.cloud.backend.models.HeadquarterUserPreference;
import org.bson.types.ObjectId;

public class HeadquarterUserPreferenceUtils {
    public static HeadquarterUserPreference create() {
        HeadquarterUserPreference preference = new HeadquarterUserPreference();
        preference.setLanguage(AvailableLanguage.VN);
        return preference;
    }

    public static HeadquarterUserPreference createWithAccountId(ObjectId accountId) {
        HeadquarterUserPreference preference = HeadquarterUserPreferenceUtils.create();
        preference.setHeadquarterUserAccountId(accountId);
        return preference;
    }
}
