package com.w3w.emergency.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ThreeWordAddressValidator.class)
public @interface ValidThreeWordAddress {
    String message() default "3wa address supplied has invalid format";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}