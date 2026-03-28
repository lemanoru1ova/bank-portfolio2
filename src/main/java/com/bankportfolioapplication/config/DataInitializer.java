package com.bankportfolioapplication.config;

import com.bankportfolioapplication.entity.Role;
import com.bankportfolioapplication.entity.User;
import com.bankportfolioapplication.repository.RoleRepository;
import com.bankportfolioapplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Rollar
        if (roleRepository.findByName("ROLE_USER").isEmpty()) {
            Role userRole = new Role(null, "ROLE_USER");
            roleRepository.save(userRole);
        }
        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
            Role adminRole = new Role(null, "ROLE_ADMIN");
            roleRepository.save(adminRole);
        }

        // Admin user (idempotent)
        if (userRepository.findByEmail("admin@bank.local").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@bank.local");
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            admin.setFullName("System Administrator");

            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            admin.setRoles(Set.of(adminRole));

            userRepository.save(admin);
        }
    }
}