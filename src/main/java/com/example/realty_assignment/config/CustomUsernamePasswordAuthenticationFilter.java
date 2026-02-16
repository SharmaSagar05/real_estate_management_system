package com.example.realty_assignment.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

public class CustomUsernamePasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private static final String ADMIN_PASSWORD_PARAMETER = "adminPassword";

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        
        if (!request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }

        String username = obtainUsername(request);
        String password = obtainPassword(request);
        String adminPassword = request.getParameter(ADMIN_PASSWORD_PARAMETER);

        username = (username != null) ? username.trim() : "";
        password = (password != null) ? password : "";
        adminPassword = (adminPassword != null) ? adminPassword.trim() : "";

        // Create a custom token that includes admin password
        CustomAuthenticationToken authRequest = new CustomAuthenticationToken(username, password, adminPassword);
        
        // Allow subclasses to set the "details" property
        setDetails(request, authRequest);

        return this.getAuthenticationManager().authenticate(authRequest);
    }
}
