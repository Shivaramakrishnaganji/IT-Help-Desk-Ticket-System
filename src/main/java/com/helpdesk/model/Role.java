package com.helpdesk.model;

/**
 * Authorization roles supported by the Help Desk system.
 */
public enum Role {
    EMPLOYEE,
    ADMIN;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
