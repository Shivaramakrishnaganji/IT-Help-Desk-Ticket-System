package com.helpdesk.repository;

import com.helpdesk.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByUserCodeIgnoreCase(String userCode);
}
