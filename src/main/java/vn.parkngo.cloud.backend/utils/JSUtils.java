package vn.parkngo.cloud.backend.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class JSUtils {
    private static final Set<String> falseValues = new HashSet<>(Arrays.asList("", "null", "undefined"));

    public static String correctString(String input) {
        return falseValues.contains(input) ? null : input;
    }

    public static boolean isFalseValue(String input) {
        return falseValues.contains(input);
    }
}
