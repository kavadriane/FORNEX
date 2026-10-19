package com.fornex.model;

/**
 * Evidence entity representing digital forensic evidence associated with a case.
 */
public class Evidence {
    private String evidenceId;
    private String caseId;
    private String evidenceType;
    private String description;
    private String source;
    private String dateCollected;
    private String collectedBy;
    private String evidenceStatus; // Collected, Under Analysis, Verified, Archived
    private String hashValue;      // SHA-256 integrity hash simulation for realism
    private String remarks;

    public Evidence() {
        this.evidenceStatus = "Collected";
    }

    public Evidence(String evidenceId, String caseId, String evidenceType, String description,
                    String source, String dateCollected, String collectedBy, String evidenceStatus) {
        this.evidenceId = evidenceId;
        this.caseId = caseId;
        this.evidenceType = evidenceType;
        this.description = description;
        this.source = source;
        this.dateCollected = dateCollected;
        this.collectedBy = collectedBy;
        this.evidenceStatus = (evidenceStatus != null && !evidenceStatus.isEmpty()) ? evidenceStatus : "Collected";
    }

    public String getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(String evidenceId) {
        this.evidenceId = evidenceId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getEvidenceType() {
        return evidenceType;
    }

    public void setEvidenceType(String evidenceType) {
        this.evidenceType = evidenceType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDateCollected() {
        return dateCollected;
    }

    public void setDateCollected(String dateCollected) {
        this.dateCollected = dateCollected;
    }

    public String getCollectedBy() {
        return collectedBy;
    }

    public void setCollectedBy(String collectedBy) {
        this.collectedBy = collectedBy;
    }

    public String getEvidenceStatus() {
        return evidenceStatus;
    }

    public void setEvidenceStatus(String evidenceStatus) {
        this.evidenceStatus = evidenceStatus;
    }

    public String getHashValue() {
        return hashValue;
    }

    public void setHashValue(String hashValue) {
        this.hashValue = hashValue;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    @Override
    public String toString() {
        return "[" + evidenceId + "] (" + evidenceType + ") for Case " + caseId + " - " + evidenceStatus;
    }
}
