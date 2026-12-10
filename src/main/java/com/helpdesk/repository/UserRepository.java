package com.helpdesk.repository;

import com.helpdesk.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserCodeIgnoreCase(String userCode);

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByUserCodeIgnoreCase(String userCode);

    boolean existsByEmailIgnoreCase(String email);
}
