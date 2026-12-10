package com.helpdesk.repository;

import com.helpdesk.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByUserCodeIgnoreCase(String userCode);

    Page<Employee> findByDepartmentIgnoreCase(String department, Pageable pageable);
}
