package vn.parkngo.cloud.backend.utils;

import org.bson.types.ObjectId;
import vn.parkngo.cloud.backend.exceptions.InvalidObjectIdException;

public class ObjectIdUtils {
    public static ObjectId optional(String input) {
        if (input == null || input.matches("^\\s*$") || input.equalsIgnoreCase("null") || input.equalsIgnoreCase("undefined")) {
            return null;
        }
        if (!ObjectId.isValid(input)) {
            return null;
        }
        return new ObjectId(input);
    }

    public static ObjectId force(String input) throws InvalidObjectIdException {
        if (input == null || input.matches("^\\s*$") || input.equalsIgnoreCase("null") || input.equalsIgnoreCase("undefined")) {
            throw new InvalidObjectIdException(input);
        }
        if (!ObjectId.isValid(input)) {
            throw new InvalidObjectIdException(input);
        }
        return new ObjectId(input);
    }
}
