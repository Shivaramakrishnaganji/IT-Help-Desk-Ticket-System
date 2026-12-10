package com.helpdesk.config;

import com.helpdesk.model.User;
import com.helpdesk.repository.AdminRepository;
import com.helpdesk.repository.EmployeeRepository;
import com.helpdesk.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DataSeederTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void seedsDefaultUsersIdempotently() {
        DataSeeder seeder = new DataSeeder(userRepository, employeeRepository, adminRepository, passwordEncoder);

        seeder.run(new DefaultApplicationArguments());
        seeder.run(new DefaultApplicationArguments());

        assertThat(userRepository.count()).isEqualTo(2);
        User employee = userRepository.findByUserCodeIgnoreCase("E101").orElseThrow();
        User admin = userRepository.findByUserCodeIgnoreCase("A101").orElseThrow();
        assertThat(passwordEncoder.matches("1234", employee.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("admin123", admin.getPassword())).isTrue();
    }
}
