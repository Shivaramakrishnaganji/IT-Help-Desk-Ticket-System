package com.helpdesk.repository;

import com.helpdesk.model.Admin;
import com.helpdesk.model.Employee;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketPriority;
import com.helpdesk.model.TicketStatus;
import com.helpdesk.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class JpaRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void persistsJoinedInheritanceAndTicketRelationships() {
        Employee employee = employeeRepository.save(
                new Employee("E201", "Alice", "alice@helpdesk.local", "hashedPwd", "IT", "Analyst")
        );
        Admin admin = adminRepository.save(
                new Admin("A201", "Bob", "bob@helpdesk.local", "hashedAdminPwd", "Tier-2")
        );

        User foundEmployee = userRepository.findByUserCodeIgnoreCase("e201").orElseThrow();
        User foundAdmin = userRepository.findByUserCodeIgnoreCase("A201").orElseThrow();
        assertThat(foundEmployee).isInstanceOf(Employee.class);
        assertThat(foundAdmin).isInstanceOf(Admin.class);
        assertThat(foundEmployee.getAccessScope()).isEqualTo("EMPLOYEE:SELF_TICKETS");
        assertThat(foundAdmin.getAccessScope()).isEqualTo("ADMIN:ALL_TICKETS");

        Ticket openTicket = ticketRepository.save(
                new Ticket("VPN Issue", "Cannot connect to corporate VPN", TicketPriority.HIGH, employee)
        );
        Ticket resolvedTicket = new Ticket("Mouse Broken", "Need replacement mouse", TicketPriority.LOW, employee);
        resolvedTicket.resolve(admin, "Issued new wireless mouse");
        ticketRepository.save(resolvedTicket);

        Page<Ticket> highOpenTickets = ticketRepository.searchTickets(
                TicketStatus.OPEN, TicketPriority.HIGH, "E201", PageRequest.of(0, 10)
        );
        assertThat(highOpenTickets.getTotalElements()).isEqualTo(1);
        assertThat(highOpenTickets.getContent().getFirst().getId()).isEqualTo(openTicket.getId());

        Ticket loadedResolved = ticketRepository.findWithDetailsById(resolvedTicket.getId()).orElseThrow();
        assertThat(loadedResolved.getRaisedBy().getUserCode()).isEqualTo("E201");
        assertThat(loadedResolved.getResolvedBy().getUserCode()).isEqualTo("A201");
        assertThat(loadedResolved.getResolvedAt()).isNotNull();
        assertThat(ticketRepository.countByStatus(TicketStatus.OPEN)).isEqualTo(1);
        assertThat(ticketRepository.countByStatus(TicketStatus.RESOLVED)).isEqualTo(1);
    }
}
