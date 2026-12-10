package com.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "User code is required")
        String userCode,

        @NotBlank(message = "Password is required")
        String password
) {
}
