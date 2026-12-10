package com.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignTicketRequest(
        @NotBlank(message = "Admin user code is required")
        String adminUserCode
) {
}
