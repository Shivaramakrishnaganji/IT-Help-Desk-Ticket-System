package com.helpdesk.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin entity representing IT support staff who triage, manage, and resolve tickets.
 */
@Entity
@Table(name = "admins")
@DiscriminatorValue("ADMIN")
@PrimaryKeyJoinColumn(name = "user_id")
public class Admin extends User {

    @Column(name = "support_tier", nullable = false, length = 50)
    private String supportTier = "Tier-1";

    @OneToMany(mappedBy = "assignedTo", fetch = FetchType.LAZY)
    private List<Ticket> assignedTickets = new ArrayList<>();

    @OneToMany(mappedBy = "resolvedBy", fetch = FetchType.LAZY)
    private List<Ticket> resolvedTickets = new ArrayList<>();

    protected Admin() {
    }

    public Admin(String userCode, String name, String email, String password, String supportTier) {
        super(userCode, name, email, password, Role.ADMIN);
        this.supportTier = (supportTier == null || supportTier.isBlank()) ? "Tier-1" : supportTier;
    }

    @Override
    public String getAccessScope() {
        return "ADMIN:ALL_TICKETS";
    }

    public String getSupportTier() {
        return supportTier;
    }

    public void setSupportTier(String supportTier) {
        this.supportTier = supportTier;
    }

    public List<Ticket> getAssignedTickets() {
        return assignedTickets;
    }

    public List<Ticket> getResolvedTickets() {
        return resolvedTickets;
    }
}
