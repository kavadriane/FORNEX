package com.fornex.model;

/**
 * Case entity representing an official cybercrime investigation.
 * Connects to Complaint and assigned Investigator.
 */
public class Case {
    private String caseId;
    private String complaintId;
    private String caseTitle;
    private String caseType;
    private String description;
    private String assignedInvestigatorId;
    private String assignedInvestigatorName;
    private String dateOpened;
    private String priority; // Low, Medium, High, Critical
    private String status;   // Pending, Under Investigation, Resolved, Closed
    private String lastUpdated;

    public Case() {
        this.status = "Pending";
        this.priority = "Medium";
    }

    public Case(String caseId, String complaintId, String caseTitle, String caseType,
                String description, String assignedInvestigatorId, String assignedInvestigatorName,
                String dateOpened, String priority, String status) {
        this.caseId = caseId;
        this.complaintId = complaintId;
        this.caseTitle = caseTitle;
        this.caseType = caseType;
        this.description = description;
        this.assignedInvestigatorId = assignedInvestigatorId;
        this.assignedInvestigatorName = assignedInvestigatorName;
        this.dateOpened = dateOpened;
        this.priority = (priority != null && !priority.isEmpty()) ? priority : "Medium";
        this.status = (status != null && !status.isEmpty()) ? status : "Pending";
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getCaseTitle() {
        return caseTitle;
    }

    public void setCaseTitle(String caseTitle) {
        this.caseTitle = caseTitle;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAssignedInvestigatorId() {
        return assignedInvestigatorId;
    }

    public void setAssignedInvestigatorId(String assignedInvestigatorId) {
        this.assignedInvestigatorId = assignedInvestigatorId;
    }

    public String getAssignedInvestigatorName() {
        return assignedInvestigatorName;
    }

    public void setAssignedInvestigatorName(String assignedInvestigatorName) {
        this.assignedInvestigatorName = assignedInvestigatorName;
    }

    public String getDateOpened() {
        return dateOpened;
    }

    public void setDateOpened(String dateOpened) {
        this.dateOpened = dateOpened;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public String toString() {
        return "[" + caseId + "] " + caseTitle + " (" + priority + " / " + status + ")";
    }
}
