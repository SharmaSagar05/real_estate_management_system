package com.example.realty_assignment.config;

import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class LoadUsers {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {

            // Check and create test user (case-insensitive)
            if (userRepository.findByUsernameIgnoreCase("testuser").isEmpty()) {
                User u = new User();
                u.setUsername("testuser");
                u.setPassword(passwordEncoder.encode("test123"));
                u.setAdminUser("N");
                u.setRoleEnum(User.Role.BUYER);
                userRepository.save(u);
                System.out.println("✅ Created testuser");
            }

            // Check and create admin user (case-insensitive)
            if (userRepository.findByUsernameIgnoreCase("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123"));
                admin.setAdminUser("Y");
                admin.setRoleEnum(User.Role.ADMIN);
                userRepository.save(admin);
                System.out.println("✅ Created admin");
            }
        };
    }
}

