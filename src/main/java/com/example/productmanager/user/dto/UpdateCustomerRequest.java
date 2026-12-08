package com.example.productmanager.user.dto;

import com.example.productmanager.common.validator.VNPhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateCustomerRequest(
        @Size(max = 255)
        String fullName,

        @VNPhoneNumber
        String phone,

        @Size(max = 255)
        @Email
        String email,

        @Size(max = 500)
        String address
) {
}
