package com.helpdesk.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterEmployeeRequest(
        @NotBlank(message = "User code is required")
        @Size(min = 3, max = 30, message = "User code must be between 3 and 30 characters")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "User code may only contain letters, digits, '-' or '_'")
        String userCode,

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        String password,

        @Size(max = 100, message = "Department must not exceed 100 characters")
        String department,

        @Size(max = 100, message = "Designation must not exceed 100 characters")
        String designation
) {
}
