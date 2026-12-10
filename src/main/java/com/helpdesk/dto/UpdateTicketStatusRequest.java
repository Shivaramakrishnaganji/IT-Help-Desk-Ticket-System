package com.helpdesk.dto;

import com.helpdesk.model.TicketStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTicketStatusRequest(
        @NotNull(message = "Status is required")
        TicketStatus status,

        @Size(max = 2000, message = "Resolution notes must not exceed 2000 characters")
        String resolutionNotes
) {
}
