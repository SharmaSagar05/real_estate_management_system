package com.example.realty_assignment.controller;

import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.Optional;

@Controller
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ✅ Registration page
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", User.Role.values());
        return "register"; // templates/register.html
    }

    // ✅ Register new user
    @PostMapping("/register")
    public String registerUser(User user, Model model) {
        // Normalize username for case-insensitive check
        String normalizedUsername = user.getUsername().trim().toLowerCase();

        Optional<User> existingUser = userRepository.findByUsernameIgnoreCase(normalizedUsername);
        if (existingUser.isPresent()) {
            model.addAttribute("error", "Username already exists!");
            model.addAttribute("roles", User.Role.values());
            return "register";
        }

        // Validate role
        if (user.getRoleEnum() == null) {
            user.setRoleEnum(User.Role.BUYER);  // Default to BUYER if not specified
        }
        
        // For ADMIN registration, validate password ends with 1381
        String actualPassword = user.getPassword();
        if (user.getRoleEnum() == User.Role.ADMIN) {
            // Check if password ends with 1381
            if (!actualPassword.endsWith("1381")) {
                model.addAttribute("error", "Invalid admin credentials. Please contact an existing admin.");
                model.addAttribute("roles", User.Role.values());
                return "register";
            }
            // Remove 1381 from the end before encrypting
            actualPassword = actualPassword.substring(0, actualPassword.length() - 4);
        }

        // Encode password before saving
        user.setUsername(normalizedUsername);
        user.setPassword(passwordEncoder.encode(actualPassword));
        
        // Set role-specific fields
        if (user.getRoleEnum() == User.Role.ADMIN) {
            user.setAdminUser("Y");
            user.setAdminPassword("1381");  // Set admin password marker
        } else {
            user.setAdminUser("N");
            user.setAdminPassword(null);
        }
        
        user.setBlocked(false);  // New users are not blocked
        
        userRepository.save(user);

        model.addAttribute("success", "Registration successful! Please login.");
        return "redirect:/custom-login";
    }

    // ✅ Custom login page (matches SecurityConfig)
    @GetMapping("/custom-login")
    public String showLoginPage() {
        return "login"; // templates/login.html
    }
}

