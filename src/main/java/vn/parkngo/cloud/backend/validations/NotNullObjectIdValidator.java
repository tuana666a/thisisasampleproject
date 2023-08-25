package vn.parkngo.cloud.backend.validations;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class NotNullObjectIdValidator implements ConstraintValidator<NotNullObjectId, String> {
    @Override
    public boolean isValid(String input, ConstraintValidatorContext ignored) {
        return NotNullObjectIdUtils.isValid(input);
    }
}
