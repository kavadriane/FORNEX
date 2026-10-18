package com.fornex.model;

/**
 * Admin role class inheriting from User.
 * Demonstrates OOP Inheritance and Polymorphism.
 */
public class Admin extends User {

    public Admin() {
        super();
        setRole("ADMIN");
    }

    public Admin(int id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password, fullName, "ADMIN", email, phone);
    }

    @Override
    public boolean canManageUsers() {
        return true;
    }

    @Override
    public boolean canRegisterComplaints() {
        return true;
    }

    @Override
    public boolean canVerifyComplaints() {
        return true;
    }

    @Override
    public boolean canManageCases() {
        return true;
    }

    @Override
    public boolean canManageEvidence() {
        return true;
    }
}
