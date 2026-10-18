package com.fornex.model;

/**
 * Complaint entity class.
 * Demonstrates Encapsulation with private fields and standard getters/setters.
 */
public class Complaint {
    private String complaintId;
    private String complainantName;
    private String contact;
    private String email;
    private String complaintType;
    private String description;
    private String incidentDate;
    private String location;
    private String submittedDate;
    private String status; // Pending, Verified, Rejected, Case Created

    public Complaint() {
        this.status = "Pending";
    }

    public Complaint(String complaintId, String complainantName, String contact, String email,
                     String complaintType, String description, String incidentDate, String location,
                     String submittedDate, String status) {
        this.complaintId = complaintId;
        this.complainantName = complainantName;
        this.contact = contact;
        this.email = email;
        this.complaintType = complaintType;
        this.description = description;
        this.incidentDate = incidentDate;
        this.location = location;
        this.submittedDate = submittedDate;
        this.status = (status != null && !status.isEmpty()) ? status : "Pending";
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getComplainantName() {
        return complainantName;
    }

    public void setComplainantName(String complainantName) {
        this.complainantName = complainantName;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getComplaintType() {
        return complaintType;
    }

    public void setComplaintType(String complaintType) {
        this.complaintType = complaintType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIncidentDate() {
        return incidentDate;
    }

    public void setIncidentDate(String incidentDate) {
        this.incidentDate = incidentDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSubmittedDate() {
        return submittedDate;
    }

    public void setSubmittedDate(String submittedDate) {
        this.submittedDate = submittedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "[" + complaintId + "] " + complainantName + " (" + complaintType + ") - " + status;
    }
}
