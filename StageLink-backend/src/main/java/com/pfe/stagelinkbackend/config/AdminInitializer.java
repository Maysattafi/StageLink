
package com.pfe.stagelinkbackend.config;

import com.pfe.stagelinkbackend.entity.Admin;
import com.pfe.stagelinkbackend.repository.AdminRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Value("${app.admin.name:}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner initializeAdmin(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            // Do not create an account if credentials are missing
            if (adminName.isBlank()
                    || adminEmail.isBlank()
                    || adminPassword.isBlank()) {
                return;
            }

            // Do not create the same administrator twice
            if (adminRepository.existsByEmail(adminEmail)) {
                return;
            }

            if (adminPassword.length() < 8) {
                throw new IllegalStateException(
                        "Initial administrator password must contain at least 8 characters"
                );
            }

            Admin admin = new Admin();

            admin.setName(adminName);
            admin.setEmail(adminEmail);
            admin.setPassword(
                    passwordEncoder.encode(adminPassword)
            );

            adminRepository.save(admin);
        };
    }
}
