package com.example.productmanager.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserChangePasswordRequest(
        @NotBlank
        @Size(min = 6, max = 72)
        String oldPassword,

        @NotBlank
        @Size(min = 6, max = 72)
        String newPassword
) {
}
