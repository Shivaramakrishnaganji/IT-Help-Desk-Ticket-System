package com.helpdesk.dto;

public record TicketSummaryResponse(
        long total,
        long open,
        long inProgress,
        long resolved,
        long closed
) {
}
