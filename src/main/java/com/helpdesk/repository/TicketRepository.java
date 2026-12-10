package com.helpdesk.repository;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketPriority;
import com.helpdesk.model.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @EntityGraph(attributePaths = {"raisedBy", "assignedTo", "resolvedBy"})
    Optional<Ticket> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"raisedBy", "assignedTo", "resolvedBy"})
    Page<Ticket> findByRaisedById(Long employeeId, Pageable pageable);

    @EntityGraph(attributePaths = {"raisedBy", "assignedTo", "resolvedBy"})
    Page<Ticket> findByRaisedByIdAndStatus(Long employeeId, TicketStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"raisedBy", "assignedTo", "resolvedBy"})
    @Query("""
            SELECT t FROM Ticket t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:raisedByCode IS NULL OR LOWER(t.raisedBy.userCode) = LOWER(:raisedByCode))
            """)
    Page<Ticket> searchTickets(
            @Param("status") TicketStatus status,
            @Param("priority") TicketPriority priority,
            @Param("raisedByCode") String raisedByCode,
            Pageable pageable
    );

    long countByStatus(TicketStatus status);
}
