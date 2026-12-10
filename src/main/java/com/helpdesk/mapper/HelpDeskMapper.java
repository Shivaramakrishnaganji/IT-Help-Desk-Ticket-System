package com.helpdesk.mapper;

import com.helpdesk.dto.TicketResponse;
import com.helpdesk.dto.UserResponse;
import com.helpdesk.dto.UserSummaryResponse;
import com.helpdesk.model.Admin;
import com.helpdesk.model.Employee;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import org.springframework.stereotype.Component;

/**
 * Maps domain entities to immutable API response DTOs without exposing sensitive fields.
 */
@Component
public class HelpDeskMapper {

    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }
        String department = null;
        String designation = null;
        String supportTier = null;

        if (user instanceof Employee employee) {
            department = employee.getDepartment();
            designation = employee.getDesignation();
        } else if (user instanceof Admin admin) {
            supportTier = admin.getSupportTier();
        }

        return new UserResponse(
                user.getId(),
                user.getUserCode(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getAccessScope(),
                user.isActive(),
                department,
                designation,
                supportTier,
                user.getCreatedAt()
        );
    }

    public UserSummaryResponse toUserSummary(User user) {
        if (user == null) {
            return null;
        }
        return new UserSummaryResponse(
                user.getId(),
                user.getUserCode(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    public TicketResponse toTicketResponse(Ticket ticket) {
        if (ticket == null) {
            return null;
        }
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getResolutionNotes(),
                toUserSummary(ticket.getRaisedBy()),
                toUserSummary(ticket.getAssignedTo()),
                toUserSummary(ticket.getResolvedBy()),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getResolvedAt()
        );
    }
}
