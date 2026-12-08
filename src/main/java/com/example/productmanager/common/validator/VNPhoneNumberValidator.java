package com.example.productmanager.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VNPhoneNumberValidator implements ConstraintValidator<VNPhoneNumber, String> {
    @Override
    public boolean isValid(
            String phoneNumber,
            ConstraintValidatorContext context
    ) {
        if (phoneNumber == null) {
            return true;
        }
        return phoneNumber.matches("^(0[35789][0-9]{8}|\\+84[35789][0-9]{8})$");
    }
}
