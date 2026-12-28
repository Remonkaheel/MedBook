package com.remon.medbook.config;


import com.remon.medbook.entity.User;

import com.remon.medbook.enums.Role;

import com.remon.medbook.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.context.annotation.Profile;

import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
@Profile("dev")
public class DevUsersSeeder {


@Bean
CommandLineRunner seedDevUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {

return args -> {

User admin = ensureUser(userRepository, passwordEncoder, "System Admin", "admin@medbook.local", "Admin123!", Role.ADMIN);

User doctor = ensureUser(userRepository, passwordEncoder, "Dr. Ahmed Hassan", "doctor@medbook.local", "Doctor123!", Role.DOCTOR);

User patient = ensureUser(userRepository, passwordEncoder, "Sara Ali", "patient@medbook.local", "Patient123!", Role.PATIENT);


System.out.println("dev users -> admin id=" + admin.getId()

+ ", doctor id=" + doctor.getId()

+ ", patient id=" + patient.getId());

};

}


private static User ensureUser(UserRepository repo, PasswordEncoder encoder,

String fullName, String email, String rawPassword, Role role) {

return repo.findByEmail(email).orElseGet(() -> {

User user = new User();

user.setFullName(fullName);

user.setEmail(email);

user.setPassword(encoder.encode(rawPassword));

user.setRole(role);

user.setEmailVerified(true);

return repo.save(user);

});

}

}