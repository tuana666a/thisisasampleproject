package vn.parkngo.cloud.backend.validations;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.List;

public class NotNullObjectIdListValidator implements ConstraintValidator<NotNullObjectId, List<String>> {
    @Override
    public boolean isValid(List<String> stringList, ConstraintValidatorContext ignored) {
        return stringList.stream().allMatch(x -> NotNullObjectIdUtils.isValid(x));
    }
}
