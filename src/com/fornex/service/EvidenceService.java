package com.fornex.service;

import com.fornex.dao.EvidenceDAO;
import com.fornex.model.Evidence;
import com.fornex.util.PasswordUtil;
import com.fornex.util.ValidationUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service managing digital evidence acquisition, integrity verification, and storage.
 */
public class EvidenceService {

    private final EvidenceDAO evidenceDAO;

    public EvidenceService() {
        this.evidenceDAO = new EvidenceDAO();
    }

    public List<Evidence> getAllEvidence() {
        return evidenceDAO.getAllEvidence();
    }

    public List<Evidence> getEvidenceForCase(String caseId) {
        if (!ValidationUtil.isNotEmpty(caseId)) {
            return getAllEvidence();
        }
        return evidenceDAO.getEvidenceByCaseId(caseId.trim());
    }

    public Evidence addEvidence(String caseId, String type, String description,
                                String source, String dateCollected, String collectedBy,
                                String status, String remarks) throws IllegalArgumentException {

        if (!ValidationUtil.isNotEmpty(caseId)) {
            throw new IllegalArgumentException("Case ID is required to link evidence.");
        }
        if (!ValidationUtil.isNotEmpty(type)) {
            throw new IllegalArgumentException("Evidence type is required.");
        }
        if (!ValidationUtil.isNotEmpty(description)) {
            throw new IllegalArgumentException("Evidence description is required.");
        }
        if (!ValidationUtil.isNotEmpty(source)) {
            throw new IllegalArgumentException("Evidence source/origin device is required.");
        }
        if (!ValidationUtil.isNotEmpty(dateCollected)) {
            dateCollected = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
        if (!ValidationUtil.isNotEmpty(collectedBy)) {
            collectedBy = "Forensic Investigator";
        }
        if (!ValidationUtil.isNotEmpty(status)) {
            status = "Collected";
        }

        String evidenceId = evidenceDAO.generateNextId();

        // Calculate cryptographic SHA-256 fingerprint for forensic simulation
        String rawSeed = evidenceId + ":" + caseId + ":" + description + ":" + System.currentTimeMillis();
        String sha256Hash = PasswordUtil.hashPassword(rawSeed);

        Evidence ev = new Evidence(
                evidenceId, caseId.trim(), type.trim(), description.trim(),
                source.trim(), dateCollected.trim(), collectedBy.trim(), status.trim()
        );
        ev.setHashValue(sha256Hash);
        ev.setRemarks(remarks != null ? remarks.trim() : "Initial acquisition logged.");

        boolean success = evidenceDAO.insert(ev);
        if (!success) {
            throw new RuntimeException("Failed to register evidence in forensic database.");
        }

        return ev;
    }

    public boolean updateStatus(String evidenceId, String newStatus) {
        return evidenceDAO.updateStatus(evidenceId, newStatus);
    }

    public String getNextId() {
        return evidenceDAO.generateNextId();
    }
}
