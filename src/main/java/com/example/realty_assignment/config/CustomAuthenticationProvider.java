package com.example.realty_assignment.config;

import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String ADMIN_SPECIAL_PASSWORD = "1381";

    public CustomAuthenticationProvider(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String usernameInput = authentication.getName();
        String password = authentication.getCredentials().toString();
        
        String actualUsername = usernameInput;
        String adminPasswordInput = "";
        
        // Check if username contains admin password (format: username:1381)
        if (usernameInput.contains(":")) {
            String[] parts = usernameInput.split(":", 2);
            actualUsername = parts[0];
            adminPasswordInput = parts.length > 1 ? parts[1] : "";
        }

        // Find user
        User user = userRepository.findByUsernameIgnoreCase(actualUsername.trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        // Check if user is blocked 
        if (user.getBlocked()) {
            throw new BadCredentialsException("Your account has been blocked. Please contact administrator.");
        }

        // For ADMIN users, validate password format: actualPassword + 1381
        String actualPassword = password;
        if (user.getRoleEnum() == User.Role.ADMIN) {
            // Check if user has admin password marker in database
            if (user.getAdminPassword() == null || !ADMIN_SPECIAL_PASSWORD.equals(user.getAdminPassword())) {
                throw new BadCredentialsException("Invalid admin account. This account is not authorized as admin.");
            }
            // Check if admin password was provided in username (role dropdown adds :1381)
            if (adminPasswordInput == null || adminPasswordInput.isEmpty()) {
                throw new BadCredentialsException("Please select Admin role from dropdown.");
            }
            // Validate the admin password from username
            if (!ADMIN_SPECIAL_PASSWORD.equals(adminPasswordInput.trim())) {
                throw new BadCredentialsException("Invalid admin access.");
            }
            // Admin password must end with 1381
            if (!password.endsWith(ADMIN_SPECIAL_PASSWORD)) {
                throw new BadCredentialsException("Invalid admin credentials.");
            }
            // Remove 1381 from the end to get actual password
            actualPassword = password.substring(0, password.length() - 4);
        } else {
            // Non-admin users should NOT provide admin password in username
            if (adminPasswordInput != null && !adminPasswordInput.isEmpty()) {
                throw new BadCredentialsException("Invalid login. Please select correct role.");
            }
        }
        
        // Validate the actual password (without 1381 for admins)
        if (!passwordEncoder.matches(actualPassword, user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        // Authentication successful - create UserDetails object
        org.springframework.security.core.userdetails.UserDetails principal = 
            org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole())))
                .accountLocked(user.getBlocked())
                .build();
        
        return new UsernamePasswordAuthenticationToken(
                principal,
                password,
                principal.getAuthorities()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication) ||
               CustomAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
