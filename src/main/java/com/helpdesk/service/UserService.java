package com.helpdesk.service;

import com.helpdesk.dto.CreateAdminRequest;
import com.helpdesk.dto.PagedResponse;
import com.helpdesk.dto.RegisterEmployeeRequest;
import com.helpdesk.dto.UserResponse;
import com.helpdesk.dto.UserStatusUpdateRequest;
import com.helpdesk.exception.BadRequestException;
import com.helpdesk.exception.DuplicateResourceException;
import com.helpdesk.exception.ResourceNotFoundException;
import com.helpdesk.mapper.HelpDeskMapper;
import com.helpdesk.model.Admin;
import com.helpdesk.model.Employee;
import com.helpdesk.model.User;
import com.helpdesk.repository.AdminRepository;
import com.helpdesk.repository.EmployeeRepository;
import com.helpdesk.repository.UserRepository;
import com.helpdesk.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final HelpDeskMapper mapper;

    public UserService(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            HelpDeskMapper mapper
    ) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Transactional
    public UserResponse createEmployee(RegisterEmployeeRequest request) {
        String userCode = request.userCode().trim();
        String email = request.email().trim().toLowerCase();
        ensureUniqueCredentials(userCode, email);

        Employee employee = new Employee(
                userCode,
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                trimOrNull(request.department()),
                trimOrNull(request.designation())
        );
        Employee saved = employeeRepository.save(employee);
        return mapper.toUserResponse(saved);
    }

    @Transactional
    public UserResponse createAdmin(CreateAdminRequest request) {
        String userCode = request.userCode().trim();
        String email = request.email().trim().toLowerCase();
        ensureUniqueCredentials(userCode, email);

        Admin admin = new Admin(
                userCode,
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                trimOrNull(request.supportTier())
        );
        Admin saved = adminRepository.save(admin);
        return mapper.toUserResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> getAllUsers(Pageable pageable) {
        return PagedResponse.from(userRepository.findAll(pageable), mapper::toUserResponse);
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> getAllEmployees(String department, Pageable pageable) {
        Page<Employee> page = (department != null && !department.isBlank())
                ? employeeRepository.findByDepartmentIgnoreCase(department.trim(), pageable)
                : employeeRepository.findAll(pageable);
        return PagedResponse.from(page, mapper::toUserResponse);
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> getAllAdmins(Pageable pageable) {
        return PagedResponse.from(adminRepository.findAll(pageable), mapper::toUserResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id, UserPrincipal currentPrincipal) {
        if (!currentPrincipal.isAdmin() && !currentPrincipal.getId().equals(id)) {
            throw new AccessDeniedException("You can only view your own user profile");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapper.toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByCode(String userCode, UserPrincipal currentPrincipal) {
        if (!currentPrincipal.isAdmin() && !currentPrincipal.getUserCode().equalsIgnoreCase(userCode)) {
            throw new AccessDeniedException("You can only view your own user profile");
        }
        User user = userRepository.findByUserCodeIgnoreCase(userCode.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with code: " + userCode));
        return mapper.toUserResponse(user);
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, UserStatusUpdateRequest request, Long actingAdminId) {
        if (id.equals(actingAdminId) && Boolean.FALSE.equals(request.active())) {
            throw new BadRequestException("An admin cannot deactivate their own account");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setActive(request.active());
        return mapper.toUserResponse(user);
    }

    private void ensureUniqueCredentials(String userCode, String email) {
        if (userRepository.existsByUserCodeIgnoreCase(userCode)) {
            throw new DuplicateResourceException("User code already exists: " + userCode);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
