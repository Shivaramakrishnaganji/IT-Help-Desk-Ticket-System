package com.helpdesk.service;

import com.helpdesk.dto.AuthResponse;
import com.helpdesk.dto.LoginRequest;
import com.helpdesk.dto.RegisterEmployeeRequest;
import com.helpdesk.dto.UserResponse;
import com.helpdesk.exception.ResourceNotFoundException;
import com.helpdesk.mapper.HelpDeskMapper;
import com.helpdesk.model.User;
import com.helpdesk.repository.UserRepository;
import com.helpdesk.security.JwtService;
import com.helpdesk.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserService userService;
    private final JwtService jwtService;
    private final HelpDeskMapper mapper;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            UserService userService,
            JwtService jwtService,
            HelpDeskMapper mapper
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.userService = userService;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.userCode().trim(), request.password())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + principal.getId()));

        String token = jwtService.generateToken(principal);
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                mapper.toUserResponse(user)
        );
    }

    @Transactional
    public UserResponse registerEmployee(RegisterEmployeeRequest request) {
        return userService.createEmployee(request);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String userCode) {
        User user = userRepository.findByUserCodeIgnoreCase(userCode)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with code: " + userCode));
        return mapper.toUserResponse(user);
    }
}
