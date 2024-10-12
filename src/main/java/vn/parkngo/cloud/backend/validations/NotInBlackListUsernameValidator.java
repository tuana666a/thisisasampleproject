package vn.parkngo.cloud.backend.validations;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import vn.parkngo.cloud.backend.utils.UsernameUtils;

public class NotInBlackListUsernameValidator implements ConstraintValidator<NotInBlackListUsername, String> {
    @Override
    public boolean isValid(String s, ConstraintValidatorContext ignored) {
        return !UsernameUtils.isInBlackList(s);
    }
}
