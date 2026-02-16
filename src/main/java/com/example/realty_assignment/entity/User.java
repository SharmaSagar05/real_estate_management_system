package com.example.realty_assignment.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "DEMO_USERS")
public class User {

    public enum Role {
        ADMIN, SELLER, BUYER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "demo_users_seq_gen")
    @SequenceGenerator(name = "demo_users_seq_gen", sequenceName = "DEMO_USERS_SEQ", allocationSize = 1)
    @Column(name = "USER_ID")
    private Long id;

    @Column(name = "USER_NAME", unique = true, nullable = false)
    private String username;

    @Column(name = "PASSWORD", nullable = false)
    private String password;

    @Column(name = "ADMIN_USER")
    private String adminUser;  // Y/N (kept for backward compatibility)

    @Enumerated(EnumType.STRING)
    @Column(name = "ROLE", nullable = false)
    private Role role = Role.BUYER;  // Default role

    @Column(name = "CREATED_ON")
    private Date createdOn;

    @Column(name = "QUOTA")
    private Long quota;

    @Column(name = "PRODUCTS")
    private String products;

    @Column(name = "EXPIRES_ON")
    private Date expiresOn;
    
    @Column(name = "BLOCKED")
    private Boolean blocked = false;  // Default not blocked
    
    @Column(name = "ADMIN_PASSWORD")
    private String adminPassword;  // Special password for admin verification

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAdminUser() { return adminUser; }
    public void setAdminUser(String adminUser) { this.adminUser = adminUser; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }

    public Long getQuota() { return quota; }
    public void setQuota(Long quota) { this.quota = quota; }

    public String getProducts() { return products; }
    public void setProducts(String products) { this.products = products; }

    public Date getExpiresOn() { return expiresOn; }
    public void setExpiresOn(Date expiresOn) { this.expiresOn = expiresOn; }
    
    public Boolean getBlocked() { return blocked != null ? blocked : false; }
    public void setBlocked(Boolean blocked) { this.blocked = blocked; }
    
    public String getAdminPassword() { return adminPassword; }
    public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }

    // Role enum getter/setter
    public Role getRoleEnum() { return role; }
    public void setRoleEnum(Role role) { this.role = role; }

    // String role getter/setter for compatibility
    public String getRole() { 
        return role != null ? role.name() : null; 
    }
    
    public void setRole(String roleString) { 
        if (roleString != null && !roleString.isBlank()) {
            this.role = Role.valueOf(roleString.toUpperCase());
        }
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role=" + role +
                '}';
    }
}
