package com.example.realty_assignment.config;

import com.example.realty_assignment.repository.UserRepository;
import com.example.realty_assignment.entity.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.util.Optional;

@Configuration
public class SecurityConfig {

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ✅ Password Encoder Bean
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ✅ Authentication Manager with custom provider
    @Bean
    public AuthenticationManager authenticationManager(CustomAuthenticationProvider customAuthenticationProvider) {
        return new ProviderManager(customAuthenticationProvider);
    }
    
    // ✅ User Details Service (case-insensitive login with blocked check)
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            // convert to lowercase for case-insensitive comparison
            String normalizedUsername = username.trim().toLowerCase();

            User user = userRepository.findByUsernameIgnoreCase(normalizedUsername)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            // Check if user is blocked
            if (user.getBlocked()) {
                throw new UsernameNotFoundException("Account is blocked");
            }

            // Use the role from the database (ADMIN, SELLER, BUYER)
            String role = user.getRole();
            if (role == null || role.isBlank()) {
                role = "USER";
            }

            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .roles(role)
                    .accountLocked(user.getBlocked())  // Lock account if blocked
                    .build();
        };
    }

    // ✅ Security Filter Configuration
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // Disable CSRF for easier form submissions
            .authorizeHttpRequests(auth -> auth
                    // Public access
                    .requestMatchers("/", "/home", "/custom-login", "/register", "/process-login", "/error", "/access-denied").permitAll()
                    .requestMatchers("/css/**", "/js/**", "/images/**", "/static/**").permitAll()
                    
                    // ADMIN access - can access everything
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    
                    // SELLER access
                    .requestMatchers("/seller/**").hasRole("SELLER")
                    .requestMatchers("/realty", "/realty/**").hasRole("SELLER")
                    
                    // BUYER access
                    .requestMatchers("/buyer/**").hasRole("BUYER")
                    .requestMatchers("/api/buyer/**").hasRole("BUYER")
                    
                    // Request endpoints - accessible by relevant roles
                    .requestMatchers("/request/**").hasAnyRole("BUYER", "ADMIN", "SELLER")
                    
                    .anyRequest().authenticated()
            )
            .authenticationManager(authenticationManager)
            .formLogin(form -> form
                    .loginPage("/custom-login")
                    .loginProcessingUrl("/process-login")
                    .successHandler((request, response, authentication) -> {
                        // Role-based redirect after login
                        String role = authentication.getAuthorities().iterator().next().getAuthority();
                        request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", 
                            org.springframework.security.core.context.SecurityContextHolder.getContext());
                        
                        if (role.equals("ROLE_ADMIN")) {
                            response.sendRedirect("/admin/dashboard");
                        } else if (role.equals("ROLE_SELLER")) {
                            response.sendRedirect("/seller/dashboard");
                        } else if (role.equals("ROLE_BUYER")) {
                            response.sendRedirect("/buyer/dashboard");
                        } else {
                            response.sendRedirect("/custom-login");
                        }
                    })
                    .failureUrl("/custom-login?error=true")
                    .permitAll()
            )
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/custom-login?logout=true")
                    .invalidateHttpSession(true)
                    .clearAuthentication(true)
                    .deleteCookies("JSESSIONID")
                    .permitAll()
            )
            .sessionManagement(session -> session
                    .maximumSessions(1)
                    .maxSessionsPreventsLogin(false)
            )
            .exceptionHandling(exception -> exception
                    .accessDeniedPage("/access-denied")
            );

        return http.build();
    }
}
