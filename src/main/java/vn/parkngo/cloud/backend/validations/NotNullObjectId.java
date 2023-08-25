package vn.parkngo.cloud.backend.validations;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {NotNullObjectIdValidator.class, NotNullObjectIdListValidator.class})
public @interface NotNullObjectId {
    String message() default "INVALID_OBJECT_ID";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
