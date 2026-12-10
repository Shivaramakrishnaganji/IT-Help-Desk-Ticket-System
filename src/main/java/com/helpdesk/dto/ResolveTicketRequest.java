package com.helpdesk.dto;

import jakarta.validation.constraints.Size;

public record ResolveTicketRequest(
        @Size(max = 2000, message = "Resolution notes must not exceed 2000 characters")
        String resolutionNotes
) {
}
