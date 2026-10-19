package com.fornex.model;

/**
 * Base User class demonstrating OOP concepts:
 * - Abstraction & Inheritance (base for Admin, Officer, Investigator)
 * - Encapsulation (private fields with public getters/setters)
 */
public abstract class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role; // ADMIN, OFFICER, INVESTIGATOR
    private String email;
    private String phone;
    private String createdAt;

    // Default constructor
    public User() {
    }

    // Parameterized constructor
    public User(int id, String username, String password, String fullName, String role, String email, String phone) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.email = email;
        this.phone = phone;
    }

    // Getters and Setters demonstrating encapsulation
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Polymorphic capability checks
    public abstract boolean canManageUsers();
    public abstract boolean canRegisterComplaints();
    public abstract boolean canVerifyComplaints();
    public abstract boolean canManageCases();
    public abstract boolean canManageEvidence();

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}
