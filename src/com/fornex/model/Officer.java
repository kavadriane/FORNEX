package com.fornex.model;

/**
 * Officer role class inheriting from User.
 * Officers register complaints, view submitted complaints and view case information.
 */
public class Officer extends User {

    public Officer() {
        super();
        setRole("OFFICER");
    }

    public Officer(int id, String username, String password, String fullName, String email, String phone) {
        super(id, username, password, fullName, "OFFICER", email, phone);
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public boolean canRegisterComplaints() {
        return true;
    }

    @Override
    public boolean canVerifyComplaints() {
        return false; // Only Admin can verify
    }

    @Override
    public boolean canManageCases() {
        return true; // Officer can create, manage, and assign cases
    }

    @Override
    public boolean canManageEvidence() {
        return false;
    }
}
