package com.helpdesk.dto;

import jakarta.validation.constraints.NotNull;

public record UserStatusUpdateRequest(
        @NotNull(message = "Active flag is required")
        Boolean active
) {
}
