package com.example.realty_assignment.config;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class CustomAuthenticationToken extends UsernamePasswordAuthenticationToken {

    private final String adminPassword;

    public CustomAuthenticationToken(String principal, String credentials, String adminPassword) {
        super(principal, credentials);
        this.adminPassword = adminPassword;
    }

    public CustomAuthenticationToken(Object principal, Object credentials, String adminPassword,
                                    Collection<? extends GrantedAuthority> authorities) {
        super(principal, credentials, authorities);
        this.adminPassword = adminPassword;
    }

    public String getAdminPassword() {
        return adminPassword;
    }
}
