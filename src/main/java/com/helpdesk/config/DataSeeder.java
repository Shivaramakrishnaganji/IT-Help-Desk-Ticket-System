package com.helpdesk.config;

import com.helpdesk.model.Admin;
import com.helpdesk.model.Employee;
import com.helpdesk.repository.AdminRepository;
import com.helpdesk.repository.EmployeeRepository;
import com.helpdesk.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds default Employee (E101 / Shiva) and Admin (A101 / Ramesh) accounts
 * matching the original console application when the database has not been initialized.
 */
@Component
@Profile("!test")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!userRepository.existsByUserCodeIgnoreCase("E101")) {
            Employee defaultEmployee = new Employee(
                    "E101",
                    "Shiva",
                    "shiva@helpdesk.local",
                    passwordEncoder.encode("1234"),
                    "Engineering",
                    "Software Engineer"
            );
            employeeRepository.save(defaultEmployee);
            log.info("Seeded default employee account: E101");
        }

        if (!userRepository.existsByUserCodeIgnoreCase("A101")) {
            Admin defaultAdmin = new Admin(
                    "A101",
                    "Ramesh",
                    "ramesh@helpdesk.local",
                    passwordEncoder.encode("admin123"),
                    "Tier-2"
            );
            adminRepository.save(defaultAdmin);
            log.info("Seeded default admin account: A101");
        }
    }
}
