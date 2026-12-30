package com.example.bank.jpa.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "customer")
public class UserEntity {
    @Id
    private String id;
    private String name;
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role = UserRole.CUSTOMER;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = java.time.LocalDateTime.now();
        if (role == null) role = UserRole.CUSTOMER;
    }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String h) { this.passwordHash = h; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole r) { this.role = r; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime t) { this.createdAt = t; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
