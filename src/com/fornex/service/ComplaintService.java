package com.fornex.service;

import com.fornex.dao.ComplaintDAO;
import com.fornex.model.Complaint;
import com.fornex.util.ValidationUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service managing complaint operations and business rules.
 */
public class ComplaintService {

    private final ComplaintDAO complaintDAO;

    public ComplaintService() {
        this.complaintDAO = new ComplaintDAO();
    }

    public List<Complaint> getAllComplaints() {
        return complaintDAO.getAllComplaints();
    }

    public Complaint getComplaintById(String id) {
        return complaintDAO.findById(id);
    }

    public List<Complaint> searchComplaints(String keyword) {
        if (!ValidationUtil.isNotEmpty(keyword)) {
            return getAllComplaints();
        }
        return complaintDAO.searchComplaints(keyword);
    }

    public Complaint registerComplaint(String name, String contact, String email,
                                       String type, String description, String incidentDate,
                                       String location) throws IllegalArgumentException {

        if (!ValidationUtil.isNotEmpty(name)) {
            throw new IllegalArgumentException("Complainant name is required.");
        }
        if (!ValidationUtil.isNotEmpty(contact)) {
            throw new IllegalArgumentException("Contact number is required.");
        }
        if (ValidationUtil.isNotEmpty(email) && !ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }
        if (!ValidationUtil.isNotEmpty(type)) {
            throw new IllegalArgumentException("Please select a cyber crime complaint type.");
        }
        if (!ValidationUtil.isNotEmpty(description)) {
            throw new IllegalArgumentException("Incident description is required.");
        }
        if (!ValidationUtil.isNotEmpty(incidentDate)) {
            incidentDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
        if (!ValidationUtil.isNotEmpty(location)) {
            location = "Online / Unspecified";
        }

        String complaintId = complaintDAO.generateNextId();
        String submittedDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        Complaint complaint = new Complaint(
                complaintId, name.trim(), contact.trim(),
                email != null ? email.trim() : "",
                type.trim(), description.trim(),
                incidentDate.trim(), location.trim(),
                submittedDate, "Pending"
        );

        boolean success = complaintDAO.insert(complaint);
        if (!success) {
            throw new RuntimeException("Failed to save complaint to database.");
        }
        return complaint;
    }

    public boolean verifyComplaint(String complaintId) {
        return complaintDAO.updateStatus(complaintId, "Verified");
    }

    public boolean rejectComplaint(String complaintId) {
        return complaintDAO.updateStatus(complaintId, "Rejected");
    }

    public boolean markCaseCreated(String complaintId) {
        return complaintDAO.updateStatus(complaintId, "Case Created");
    }

    public String getNextId() {
        return complaintDAO.generateNextId();
    }
}
