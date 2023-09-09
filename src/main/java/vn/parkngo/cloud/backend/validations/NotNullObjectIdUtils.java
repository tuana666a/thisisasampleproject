package vn.parkngo.cloud.backend.validations;

import org.bson.types.ObjectId;
import org.springframework.util.StringUtils;

public class NotNullObjectIdUtils {
    public static boolean isValid(String input) {
        if (input == null || StringUtils.hasText(input) || input.equalsIgnoreCase("null") || input.equalsIgnoreCase("undefined")) {
            return false;
        }
        return ObjectId.isValid(input);
    }
}
