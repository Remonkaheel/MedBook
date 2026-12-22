package com.remon.medbook.config;

import com.remon.medbook.entity.User;
import com.remon.medbook.enums.Role;
import com.remon.medbook.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class AdminSeedRunner {

    @Bean
    CommandLineRunner seedAdmin(UserRepository userRepository) {
        return args -> {
            String adminEmail = "admin@medbook.local";
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = new User();
                admin.setFullName("System Admin");
                admin.setEmail(adminEmail);
                admin.setPassword("change-me-in-dev"); // لاحقاً PasswordEncoder
                admin.setRole(Role.ADMIN);
                admin.setEmailVerified(true);
                userRepository.save(admin);
            }
        };
    }
}