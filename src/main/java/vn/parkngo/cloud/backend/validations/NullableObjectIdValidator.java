package vn.parkngo.cloud.backend.validations;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class NullableObjectIdValidator implements ConstraintValidator<NullableObjectId, String> {
    @Override
    public boolean isValid(String input, ConstraintValidatorContext ignored) {
        return NullableObjectIdUtils.isValid(input);
    }
}
