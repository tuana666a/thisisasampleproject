package vn.parkngo.cloud.backend.validations;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class UsernameUtils {
    public static Set<String> BLACK_LIST = new HashSet<>(Arrays.asList(
            "admin",
            "root",
            "guest",
            "test",
            "anonymousUser"
    ));

    public static boolean isInBlackList(String s) {
        return BLACK_LIST.contains(s);
    }
}
