package vn.parkngo.cloud.backend.utils;

import vn.parkngo.cloud.backend.utils.exceptions.InvalidObjectIdException;
import org.bson.types.ObjectId;

public class ObjectIdUtils {
    public static ObjectId optionalObjectId(String input) {
        if (input == null || input.matches("^\\s*$") || input.equalsIgnoreCase("null") || input.equalsIgnoreCase("undefined")) {
            return null;
        }
        if (!ObjectId.isValid(input)) {
            return null;
        }
        return new ObjectId(input);
    }

    public static ObjectId requireObjectId(String input) throws InvalidObjectIdException {
        if (input == null || input.matches("^\\s*$") || input.equalsIgnoreCase("null") || input.equalsIgnoreCase("undefined")) {
            throw new InvalidObjectIdException(input);
        }
        if (!ObjectId.isValid(input)) {
            throw new InvalidObjectIdException(input);
        }
        return new ObjectId(input);
    }
}
