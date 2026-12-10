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
 * Employee entity representing users who raise and track their own support tickets.
 */
@Entity
@Table(name = "employees")
@DiscriminatorValue("EMPLOYEE")
@PrimaryKeyJoinColumn(name = "user_id")
public class Employee extends User {

    @Column(nullable = false, length = 100)
    private String department = "General";

    @Column(length = 100)
    private String designation;

    @OneToMany(mappedBy = "raisedBy", fetch = FetchType.LAZY)
    private List<Ticket> tickets = new ArrayList<>();

    protected Employee() {
    }

    public Employee(String userCode, String name, String email, String password, String department, String designation) {
        super(userCode, name, email, password, Role.EMPLOYEE);
        this.department = (department == null || department.isBlank()) ? "General" : department;
        this.designation = designation;
    }

    @Override
    public String getAccessScope() {
        return "EMPLOYEE:SELF_TICKETS";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }
}
