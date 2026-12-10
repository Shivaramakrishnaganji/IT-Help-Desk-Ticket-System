package com.helpdesk.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketStatusTest {

    @Test
    void allowsValidTransitionsAndRejectsInvalidOnes() {
        assertTrue(TicketStatus.OPEN.canTransitionTo(TicketStatus.IN_PROGRESS));
        assertTrue(TicketStatus.OPEN.canTransitionTo(TicketStatus.RESOLVED));
        assertTrue(TicketStatus.OPEN.canTransitionTo(TicketStatus.CLOSED));

        assertTrue(TicketStatus.IN_PROGRESS.canTransitionTo(TicketStatus.RESOLVED));
        assertTrue(TicketStatus.IN_PROGRESS.canTransitionTo(TicketStatus.CLOSED));
        assertFalse(TicketStatus.IN_PROGRESS.canTransitionTo(TicketStatus.OPEN));

        assertTrue(TicketStatus.RESOLVED.canTransitionTo(TicketStatus.CLOSED));
        assertFalse(TicketStatus.RESOLVED.canTransitionTo(TicketStatus.RESOLVED));
        assertFalse(TicketStatus.RESOLVED.canTransitionTo(TicketStatus.IN_PROGRESS));

        assertFalse(TicketStatus.CLOSED.canTransitionTo(TicketStatus.OPEN));
        assertFalse(TicketStatus.CLOSED.canTransitionTo(TicketStatus.RESOLVED));
        assertFalse(TicketStatus.OPEN.canTransitionTo(null));
    }
}
