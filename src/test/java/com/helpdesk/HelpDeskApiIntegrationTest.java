package com.helpdesk;

import com.helpdesk.dto.AssignTicketRequest;
import com.helpdesk.dto.CreateAdminRequest;
import com.helpdesk.dto.CreateTicketRequest;
import com.helpdesk.dto.LoginRequest;
import com.helpdesk.dto.RegisterEmployeeRequest;
import com.helpdesk.dto.ResolveTicketRequest;
import com.helpdesk.dto.UpdateTicketRequest;
import com.helpdesk.dto.UpdateTicketStatusRequest;
import com.helpdesk.dto.UserStatusUpdateRequest;
import com.helpdesk.model.Admin;
import com.helpdesk.model.TicketPriority;
import com.helpdesk.model.TicketStatus;
import com.helpdesk.repository.AdminRepository;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HelpDeskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
        userRepository.deleteAll();
        adminRepository.save(new Admin(
                "A101",
                "Ramesh",
                "ramesh@helpdesk.local",
                passwordEncoder.encode("admin123"),
                "Tier-2"
        ));
    }

    @Test
    void healthEndpointIsPublicAndUnauthenticatedProtectedEndpointsReturn401() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/tickets/my"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/tickets/my"));
    }

    @Test
    void registrationValidationDuplicateDetectionAndLoginFlow() throws Exception {
        RegisterEmployeeRequest invalidRequest = new RegisterEmployeeRequest(
                "x", "", "not-an-email", "123", "IT", "Dev"
        );
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.userCode").exists())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        RegisterEmployeeRequest validRequest = new RegisterEmployeeRequest(
                "E101", "Shiva", "shiva@helpdesk.local", "secret123", "Engineering", "Software Engineer"
        );
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userCode").value("E101"))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("E101", "wrongpass"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        String empToken = loginAndGetToken("E101", "secret123");
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + empToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userCode").value("E101"))
                .andExpect(jsonPath("$.accessScope").value("EMPLOYEE:SELF_TICKETS"));
    }

    @Test
    void fullTicketLifecycleWithRbacAndOwnershipEnforcement() throws Exception {
        registerEmployee("E101", "Shiva", "shiva@helpdesk.local", "secret123");
        registerEmployee("E102", "Priya", "priya@helpdesk.local", "secret123");

        String shivaToken = loginAndGetToken("E101", "secret123");
        String priyaToken = loginAndGetToken("E102", "secret123");
        String adminToken = loginAndGetToken("A101", "admin123");

        // Admin cannot raise a ticket (Employee role required)
        mockMvc.perform(post("/api/tickets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateTicketRequest("Test", "Admin test desc", TicketPriority.LOW))))
                .andExpect(status().isForbidden());

        // Employee raises ticket
        MvcResult createdResult = mockMvc.perform(post("/api/tickets")
                        .header("Authorization", "Bearer " + shivaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateTicketRequest("Laptop Wi-Fi Drops", "Wi-Fi disconnects every 10 minutes", TicketPriority.HIGH))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/tickets/")))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.raisedBy.userCode").value("E101"))
                .andReturn();

        long ticketId = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();

        // Owner can view & update OPEN ticket
        mockMvc.perform(get("/api/tickets/my")
                        .header("Authorization", "Bearer " + shivaToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(ticketId));

        mockMvc.perform(put("/api/tickets/" + ticketId)
                        .header("Authorization", "Bearer " + shivaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateTicketRequest("Laptop Wi-Fi Drops Frequently", "Updated detailed description", TicketPriority.CRITICAL))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("CRITICAL"));

        // Different employee cannot view, update, or delete Shiva's ticket (IDOR prevention)
        mockMvc.perform(get("/api/tickets/" + ticketId)
                        .header("Authorization", "Bearer " + priyaToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/tickets/" + ticketId)
                        .header("Authorization", "Bearer " + priyaToken))
                .andExpect(status().isForbidden());

        // Employee cannot list all tickets or resolve tickets
        mockMvc.perform(get("/api/tickets")
                        .header("Authorization", "Bearer " + shivaToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/tickets/" + ticketId + "/resolve")
                        .header("Authorization", "Bearer " + shivaToken))
                .andExpect(status().isForbidden());

        // Admin views all tickets with filter, assigns, then resolves
        mockMvc.perform(get("/api/tickets?status=OPEN&priority=CRITICAL&raisedByCode=E101")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(patch("/api/tickets/" + ticketId + "/assign")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTicketRequest("A101"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.assignedTo.userCode").value("A101"));

        // Employee can no longer edit once ticket is IN_PROGRESS
        mockMvc.perform(put("/api/tickets/" + ticketId)
                        .header("Authorization", "Bearer " + shivaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateTicketRequest("New Title", "Updated description text", TicketPriority.LOW))))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/tickets/" + ticketId + "/resolve")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResolveTicketRequest("Updated wireless driver"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolvedBy.userCode").value("A101"))
                .andExpect(jsonPath("$.resolutionNotes").value("Updated wireless driver"))
                .andExpect(jsonPath("$.resolvedAt").exists());

        // Resolving an already resolved ticket fails with 409 Conflict
        mockMvc.perform(patch("/api/tickets/" + ticketId + "/resolve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already RESOLVED")));

        // Admin transitions RESOLVED -> CLOSED
        mockMvc.perform(patch("/api/tickets/" + ticketId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateTicketStatusRequest(TicketStatus.CLOSED, "Confirmed with user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        // Summary counts match
        mockMvc.perform(get("/api/tickets/summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.closed").value(1));
    }

    @Test
    void exceptionHandlingForTypeMismatchNotFoundAndAdminUserManagement() throws Exception {
        registerEmployee("E101", "Shiva", "shiva@helpdesk.local", "secret123");
        String shivaToken = loginAndGetToken("E101", "secret123");
        String adminToken = loginAndGetToken("A101", "admin123");

        // Non-numeric ID -> 400 Bad Request
        mockMvc.perform(get("/api/tickets/abc")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Non-existent ID -> 404 Not Found
        mockMvc.perform(get("/api/tickets/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // Employee cannot create an Admin -> 403 Forbidden
        CreateAdminRequest newAdmin = new CreateAdminRequest("A102", "Neha", "neha@helpdesk.local", "strongpass123", "Tier-1");
        mockMvc.perform(post("/api/users/admins")
                        .header("Authorization", "Bearer " + shivaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newAdmin)))
                .andExpect(status().isForbidden());

        // Admin creates another Admin -> 201 Created
        mockMvc.perform(post("/api/users/admins")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newAdmin)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.supportTier").value("Tier-1"));

        // Admin cannot deactivate themselves -> 400 Bad Request
        long adminId = userRepository.findByUserCodeIgnoreCase("A101").orElseThrow().getId();
        mockMvc.perform(patch("/api/users/" + adminId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserStatusUpdateRequest(false))))
                .andExpect(status().isBadRequest());

        // Admin deactivates employee -> subsequent login fails with 401
        long empId = userRepository.findByUserCodeIgnoreCase("E101").orElseThrow().getId();
        mockMvc.perform(patch("/api/users/" + empId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserStatusUpdateRequest(false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("E101", "secret123"))))
                .andExpect(status().isUnauthorized());
    }

    private void registerEmployee(String code, String name, String email, String password) throws Exception {
        RegisterEmployeeRequest request = new RegisterEmployeeRequest(code, name, email, password, "Engineering", "Engineer");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    private String loginAndGetToken(String userCode, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(userCode, password))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("accessToken").asString();
    }
}
