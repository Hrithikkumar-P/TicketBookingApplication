package com.hk.ticketbooking.app.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD,ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FutureByHoursValidator.class)
public @interface FutureByHours {
    String message() default "Must br at least {hours} in the future";

    int hours() default 24;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
