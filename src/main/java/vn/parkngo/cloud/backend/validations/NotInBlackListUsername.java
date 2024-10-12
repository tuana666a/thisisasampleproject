package vn.parkngo.cloud.backend.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {NotInBlackListUsernameValidator.class})
public @interface NotInBlackListUsername {
    String message() default "BLACK_LIST_USERNAME";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
