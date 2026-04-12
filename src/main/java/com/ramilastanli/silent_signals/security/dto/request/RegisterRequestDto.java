package com.ramilastanli.silent_signals.security.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 30, message = "Username length should be between 3 and 30 characters")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email address must be a valid value")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 50, message = "Password length must be between 8 and 50 characters")
        String password

) {
}