package com.helpdesk.service;

import com.helpdesk.dto.AssignTicketRequest;
import com.helpdesk.dto.CreateTicketRequest;
import com.helpdesk.dto.PagedResponse;
import com.helpdesk.dto.ResolveTicketRequest;
import com.helpdesk.dto.TicketResponse;
import com.helpdesk.dto.TicketSummaryResponse;
import com.helpdesk.dto.UpdateTicketRequest;
import com.helpdesk.dto.UpdateTicketStatusRequest;
import com.helpdesk.exception.InvalidTicketStateException;
import com.helpdesk.exception.ResourceNotFoundException;
import com.helpdesk.mapper.HelpDeskMapper;
import com.helpdesk.model.Admin;
import com.helpdesk.model.Employee;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketPriority;
import com.helpdesk.model.TicketStatus;
import com.helpdesk.repository.AdminRepository;
import com.helpdesk.repository.EmployeeRepository;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EmployeeRepository employeeRepository;
    private final AdminRepository adminRepository;
    private final HelpDeskMapper mapper;

    public TicketService(
            TicketRepository ticketRepository,
            EmployeeRepository employeeRepository,
            AdminRepository adminRepository,
            HelpDeskMapper mapper
    ) {
        this.ticketRepository = ticketRepository;
        this.employeeRepository = employeeRepository;
        this.adminRepository = adminRepository;
        this.mapper = mapper;
    }

    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request, String employeeUserCode) {
        Employee employee = findEmployeeByCode(employeeUserCode);
        Ticket ticket = new Ticket(
                request.title().trim(),
                request.description().trim(),
                request.priority() != null ? request.priority() : TicketPriority.MEDIUM,
                employee
        );
        Ticket saved = ticketRepository.save(ticket);
        return mapper.toTicketResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TicketResponse> getMyTickets(String employeeUserCode, TicketStatus status, Pageable pageable) {
        Employee employee = findEmployeeByCode(employeeUserCode);
        Page<Ticket> page = (status != null)
                ? ticketRepository.findByRaisedByIdAndStatus(employee.getId(), status, pageable)
                : ticketRepository.findByRaisedById(employee.getId(), pageable);
        return PagedResponse.from(page, mapper::toTicketResponse);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TicketResponse> getAllTickets(
            TicketStatus status,
            TicketPriority priority,
            String raisedByCode,
            Pageable pageable
    ) {
        String normalizedCode = (raisedByCode == null || raisedByCode.isBlank()) ? null : raisedByCode.trim();
        Page<Ticket> page = ticketRepository.searchTickets(status, priority, normalizedCode, pageable);
        return PagedResponse.from(page, mapper::toTicketResponse);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long id, UserPrincipal currentPrincipal) {
        Ticket ticket = findTicketWithDetails(id);
        verifyTicketReadAccess(ticket, currentPrincipal);
        return mapper.toTicketResponse(ticket);
    }

    @Transactional
    public TicketResponse updateTicket(Long id, UpdateTicketRequest request, UserPrincipal currentPrincipal) {
        Ticket ticket = findTicketWithDetails(id);
        if (!ticket.getRaisedBy().getId().equals(currentPrincipal.getId())) {
            throw new AccessDeniedException("Employees can only edit their own tickets");
        }
        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new InvalidTicketStateException("Only OPEN tickets can be updated (current status: " + ticket.getStatus() + ")");
        }

        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setPriority(request.priority());
        return mapper.toTicketResponse(ticket);
    }

    @Transactional
    public TicketResponse assignTicket(Long id, AssignTicketRequest request) {
        Ticket ticket = findTicketWithDetails(id);
        if (ticket.getStatus() == TicketStatus.RESOLVED || ticket.getStatus() == TicketStatus.CLOSED) {
            throw new InvalidTicketStateException("Cannot assign a " + ticket.getStatus() + " ticket");
        }
        Admin admin = findAdminByCode(request.adminUserCode());
        ticket.assignTo(admin);
        return mapper.toTicketResponse(ticket);
    }

    @Transactional
    public TicketResponse resolveTicket(Long id, ResolveTicketRequest request, String adminUserCode) {
        Ticket ticket = findTicketWithDetails(id);
        if (ticket.getStatus() == TicketStatus.RESOLVED || ticket.getStatus() == TicketStatus.CLOSED) {
            throw new InvalidTicketStateException("Ticket #" + id + " is already " + ticket.getStatus());
        }
        Admin admin = findAdminByCode(adminUserCode);
        String notes = (request != null && request.resolutionNotes() != null && !request.resolutionNotes().isBlank())
                ? request.resolutionNotes().trim()
                : null;
        ticket.resolve(admin, notes);
        return mapper.toTicketResponse(ticket);
    }

    @Transactional
    public TicketResponse updateTicketStatus(Long id, UpdateTicketStatusRequest request, String adminUserCode) {
        Ticket ticket = findTicketWithDetails(id);
        TicketStatus targetStatus = request.status();
        if (!ticket.getStatus().canTransitionTo(targetStatus)) {
            throw new InvalidTicketStateException(
                    "Invalid ticket status transition from " + ticket.getStatus() + " to " + targetStatus
            );
        }
        Admin admin = findAdminByCode(adminUserCode);
        String notes = (request.resolutionNotes() != null && !request.resolutionNotes().isBlank())
                ? request.resolutionNotes().trim()
                : null;
        ticket.transitionTo(targetStatus, admin, notes);
        return mapper.toTicketResponse(ticket);
    }

    @Transactional
    public void deleteTicket(Long id, UserPrincipal currentPrincipal) {
        Ticket ticket = findTicketWithDetails(id);
        if (!currentPrincipal.isAdmin()) {
            if (!ticket.getRaisedBy().getId().equals(currentPrincipal.getId())) {
                throw new AccessDeniedException("Employees can only delete their own tickets");
            }
            if (ticket.getStatus() != TicketStatus.OPEN) {
                throw new InvalidTicketStateException("Employees can only delete OPEN tickets");
            }
        }
        ticketRepository.delete(ticket);
    }

    @Transactional(readOnly = true)
    public TicketSummaryResponse getSummary() {
        long open = ticketRepository.countByStatus(TicketStatus.OPEN);
        long inProgress = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long resolved = ticketRepository.countByStatus(TicketStatus.RESOLVED);
        long closed = ticketRepository.countByStatus(TicketStatus.CLOSED);
        return new TicketSummaryResponse(open + inProgress + resolved + closed, open, inProgress, resolved, closed);
    }

    private Ticket findTicketWithDetails(Long id) {
        return ticketRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
    }

    private Employee findEmployeeByCode(String userCode) {
        return employeeRepository.findByUserCodeIgnoreCase(userCode.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with code: " + userCode));
    }

    private Admin findAdminByCode(String userCode) {
        return adminRepository.findByUserCodeIgnoreCase(userCode.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found with code: " + userCode));
    }

    private void verifyTicketReadAccess(Ticket ticket, UserPrincipal currentPrincipal) {
        if (!currentPrincipal.isAdmin() && !ticket.getRaisedBy().getId().equals(currentPrincipal.getId())) {
            throw new AccessDeniedException("You do not have permission to view ticket #" + ticket.getId());
        }
    }
}
