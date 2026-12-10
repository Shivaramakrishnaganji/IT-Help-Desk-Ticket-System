package com.helpdesk.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.helpdesk.model.TicketPriority;
import com.helpdesk.model.TicketStatus;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TicketResponse(
        Long id,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        String resolutionNotes,
        UserSummaryResponse raisedBy,
        UserSummaryResponse assignedTo,
        UserSummaryResponse resolvedBy,
        Instant createdAt,
        Instant updatedAt,
        Instant resolvedAt
) {
}
