package com.hk.ticketbooking.app.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDateTime;

public class FutureByHoursValidator implements ConstraintValidator<FutureByHours, LocalDateTime> {

    private int hours;

    @Override
    public void initialize(FutureByHours annotation){
        this.hours = annotation.hours();
    }

    @Override
    public boolean isValid(LocalDateTime dateTime, ConstraintValidatorContext context){
        if(dateTime == null){
            return true;
        }
        return dateTime.isAfter(LocalDateTime.now().plusHours(hours));
    }
}
