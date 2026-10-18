package com.fornex.model;

/**
 * Investigator role class inheriting from User.
 * Adds forensic specialization, department, availability status, and workload count.
 */
public class Investigator extends User {
    private String investigatorId; // e.g. INV-101
    private String department;     // e.g. Cyber Forensics, Financial Fraud, Malware Analysis
    private String specialization; // e.g. Cryptanalysis, Dark Web Tracking, Memory Forensics
    private boolean available;     // true = Available, false = On Duty / Busy
    private int assignedCasesCount;

    public Investigator() {
        super();
        setRole("INVESTIGATOR");
        this.available = true;
        this.assignedCasesCount = 0;
    }

    public Investigator(int id, String username, String password, String fullName, String email, String phone,
                        String investigatorId, String department, String specialization, boolean available, int assignedCasesCount) {
        super(id, username, password, fullName, "INVESTIGATOR", email, phone);
        this.investigatorId = investigatorId;
        this.department = department;
        this.specialization = specialization;
        this.available = available;
        this.assignedCasesCount = assignedCasesCount;
    }

    public String getInvestigatorId() {
        return investigatorId;
    }

    public void setInvestigatorId(String investigatorId) {
        this.investigatorId = investigatorId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getAssignedCasesCount() {
        return assignedCasesCount;
    }

    public void setAssignedCasesCount(int assignedCasesCount) {
        this.assignedCasesCount = assignedCasesCount;
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public boolean canRegisterComplaints() {
        return false;
    }

    @Override
    public boolean canVerifyComplaints() {
        return false;
    }

    @Override
    public boolean canManageCases() {
        return true; // Can update status and notes of assigned cases
    }

    @Override
    public boolean canManageEvidence() {
        return true; // Can collect and register evidence
    }

    @Override
    public String toString() {
        return (investigatorId != null ? investigatorId + " - " : "") + getFullName() + " (" + specialization + ")";
    }
}
