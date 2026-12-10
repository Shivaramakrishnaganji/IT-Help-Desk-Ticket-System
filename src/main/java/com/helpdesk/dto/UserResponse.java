package com.helpdesk.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.helpdesk.model.Role;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserResponse(
        Long id,
        String userCode,
        String name,
        String email,
        Role role,
        String accessScope,
        boolean active,
        String department,
        String designation,
        String supportTier,
        Instant createdAt
) {
}
