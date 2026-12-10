package com.helpdesk.dto;

import com.helpdesk.model.Role;

public record UserSummaryResponse(
        Long id,
        String userCode,
        String name,
        String email,
        Role role
) {
}
