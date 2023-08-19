package vn.parkngo.cloud.backend.validations;

import org.bson.types.ObjectId;
import org.springframework.util.StringUtils;

public class NullableObjectIdUtils {
    public static boolean isValid(String input) {
        if (input == null || StringUtils.isEmpty(input) || input.equalsIgnoreCase("null") || input.equalsIgnoreCase("undefined")) {
            return true;
        }
        return ObjectId.isValid(input);
    }
}
