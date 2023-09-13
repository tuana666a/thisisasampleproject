package vn.parkngo.cloud.backend.validations;

import vn.parkngo.cloud.backend.utils.UsernameUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class NotInBlackListUsernameValidator implements ConstraintValidator<NotInBlackListUsername, String> {
    @Override
    public boolean isValid(String s, ConstraintValidatorContext ignored) {
        return !UsernameUtils.isInBlackList(s);
    }
}
