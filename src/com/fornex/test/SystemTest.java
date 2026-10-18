package com.fornex.test;

import com.fornex.model.Admin;
import com.fornex.model.Case;
import com.fornex.model.CaseReport;
import com.fornex.model.Complaint;
import com.fornex.model.Evidence;
import com.fornex.model.Investigator;
import com.fornex.model.Officer;
import com.fornex.model.User;
import com.fornex.service.AuthenticationService;
import com.fornex.service.CaseService;
import com.fornex.service.ComplaintService;
import com.fornex.service.DashboardService;
import com.fornex.service.EvidenceService;
import com.fornex.service.InvestigatorService;
import com.fornex.service.ReportService;
import com.fornex.util.DatabaseConnection;

import java.util.List;
import java.util.Map;

/**
 * Complete End-to-End System & Workflow Verification Suite for FORNEX.
 */
public class SystemTest {

    public static void main(String[] args) {
        System.out.println(">>> RUNNING FORNEX AUTOMATED WORKFLOW TEST SUITE <<<");
        int passed = 0;
        int failed = 0;

        try {
            // 1. Test Database Initialization
            DatabaseConnection.getConnection();
            System.out.println("[PASS] 1. Database Connection and Schema Initialization");
            passed++;

            // 2. Test Authentication for all 3 roles
            AuthenticationService auth = new AuthenticationService();
            User admin = auth.login("admin", "admin123", "ADMIN");
            User officer = auth.login("officer", "officer123", "OFFICER");
            User invUser = auth.login("investigator", "investigator123", "INVESTIGATOR");

            if (admin instanceof Admin && officer instanceof Officer && invUser instanceof Investigator) {
                Investigator forensicInv = (Investigator) invUser;
                if (forensicInv.getInvestigatorId() != null && !forensicInv.getInvestigatorId().isEmpty()) {
                    System.out.println("[PASS] 2. Role-based Authentication with Investigator ID: " + forensicInv.getInvestigatorId() + " (" + forensicInv.getFullName() + ")");
                    passed++;
                } else {
                    System.err.println("[FAIL] 2. Investigator user has null or empty investigatorId");
                    failed++;
                }
            } else {
                System.err.println("[FAIL] 2. Authentication role mismatch");
                failed++;
            }

            // 2b. Test Investigator Assigned Cases Query
            CaseService testCaseService = new CaseService();
            Investigator forensicInv = (Investigator) invUser;
            List<Case> invCases = testCaseService.getCasesForInvestigator(forensicInv.getInvestigatorId(), forensicInv.getFullName());
            if (!invCases.isEmpty()) {
                System.out.println("[PASS] 2b. Investigator Assigned Cases Query: Found " + invCases.size() + " cases for " + forensicInv.getInvestigatorId());
                passed++;
            } else {
                System.err.println("[FAIL] 2b. Investigator assigned cases returned empty list");
                failed++;
            }

            // 2c. Test Custom User Registration & Authentication
            String testCustomUser = "test_agent_" + System.currentTimeMillis() % 10000;
            User registered = auth.register(testCustomUser, "pass1234", "Special Agent Test", "OFFICER", "test@cyber.gov.in", "+91 9111122222");
            User reAuth = auth.login(testCustomUser, "pass1234", "OFFICER");
            if (registered != null && reAuth != null && "OFFICER".equalsIgnoreCase(reAuth.getRole())) {
                System.out.println("[PASS] 2c. Custom Personnel Registration & Login: " + testCustomUser + " (Role: " + reAuth.getRole() + ")");
                passed++;
            } else {
                System.err.println("[FAIL] 2c. Custom personnel registration failed");
                failed++;
            }

            // 3. Test Complaint Registration
            ComplaintService complaintService = new ComplaintService();
            Complaint c = complaintService.registerComplaint(
                    "Priya Sharma",
                    "+91 9888877777",
                    "priya.sharma@example.com",
                    "Phishing",
                    "Victim received fake electricity bill notification asking to download malicious APK.",
                    "2026-09-22",
                    "Pune, MH"
            );
            if (c != null && c.getComplaintId().startsWith("CMP-")) {
                System.out.println("[PASS] 3. Complaint Registration & Auto-ID: " + c.getComplaintId());
                passed++;
            } else {
                System.err.println("[FAIL] 3. Complaint registration failed");
                failed++;
            }

            // 4. Test Complaint Verification
            boolean verified = complaintService.verifyComplaint(c.getComplaintId());
            Complaint rechecked = complaintService.getComplaintById(c.getComplaintId());
            if (verified && "Verified".equalsIgnoreCase(rechecked.getStatus())) {
                System.out.println("[PASS] 4. Complaint Verification (Status: " + rechecked.getStatus() + ")");
                passed++;
            } else {
                System.err.println("[FAIL] 4. Complaint verification failed");
                failed++;
            }

            // 5. Test Case Creation from Complaint
            CaseService caseService = new CaseService();
            Case crimeCase = caseService.createCase(
                    c.getComplaintId(),
                    "Electricity Bill Phishing Scam - APK Malware",
                    "Phishing",
                    "Malicious APK distribution stealing OTPs and banking credentials.",
                    "High",
                    null,
                    null
            );
            if (crimeCase != null && crimeCase.getCaseId().startsWith("CAS-")) {
                System.out.println("[PASS] 5. Case Conversion & Auto-ID: " + crimeCase.getCaseId());
                passed++;
            } else {
                System.err.println("[FAIL] 5. Case creation failed");
                failed++;
            }

            // 6. Test Investigator Workload & Assignment
            InvestigatorService invService = new InvestigatorService();
            Investigator inv = invService.getInvestigatorById("INV-001");
            int prevWorkload = inv.getAssignedCasesCount();

            boolean assigned = caseService.assignInvestigator(crimeCase.getCaseId(), inv.getInvestigatorId(), inv.getFullName());
            Investigator postInv = invService.getInvestigatorById("INV-001");
            Case updatedCase = caseService.getCaseById(crimeCase.getCaseId());

            if (assigned && postInv.getAssignedCasesCount() == prevWorkload + 1
                    && "Under Investigation".equalsIgnoreCase(updatedCase.getStatus())) {
                System.out.println("[PASS] 6. Investigator Assignment & Workload Tracking (Workload: " + postInv.getAssignedCasesCount() + ", Status: " + updatedCase.getStatus() + ")");
                passed++;
            } else {
                System.err.println("[FAIL] 6. Investigator assignment failed");
                failed++;
            }

            // 7. Test Evidence Acquisition & Cryptographic Hashing
            EvidenceService evidenceService = new EvidenceService();
            Evidence ev = evidenceService.addEvidence(
                    crimeCase.getCaseId(),
                    "Malware Binary",
                    "Decompiled APK containing SMS forwarder Trojan package 'com.fake.powerpay'.",
                    "Target Phone Storage",
                    "2026-09-23",
                    "Agent Vikram Rao",
                    "Under Analysis",
                    "Extracted via ADB forensic bridge; SHA-256 computed."
            );
            if (ev != null && ev.getHashValue() != null && ev.getHashValue().length() == 64) {
                System.out.println("[PASS] 7. Evidence Registration & SHA-256 Hash Verification: " + ev.getEvidenceId() + " (Hash: " + ev.getHashValue().substring(0, 16) + "...)");
                passed++;
            } else {
                System.err.println("[FAIL] 7. Evidence hashing failed");
                failed++;
            }

            // 8. Test Case Status Lifecycle Update
            boolean statusUpdated = caseService.updateCaseStatus(crimeCase.getCaseId(), "Resolved");
            Case resolvedCase = caseService.getCaseById(crimeCase.getCaseId());
            if (statusUpdated && "Resolved".equalsIgnoreCase(resolvedCase.getStatus())) {
                System.out.println("[PASS] 8. Case Status Lifecycle (Updated to: " + resolvedCase.getStatus() + ")");
                passed++;
            } else {
                System.err.println("[FAIL] 8. Status update failed");
                failed++;
            }

            // 9. Test Report Generation
            ReportService reportService = new ReportService();
            CaseReport report = reportService.generateReport(crimeCase.getCaseId(), admin);
            String dossier = report.toFormattedDossier();
            if (dossier.contains(crimeCase.getCaseId()) && dossier.contains("Electricity Bill Phishing")
                    && dossier.contains("Priya Sharma") && dossier.contains("Agent Vikram Rao")) {
                System.out.println("[PASS] 9. Comprehensive Case Dossier Compilation");
                passed++;
            } else {
                System.err.println("[FAIL] 9. Report compilation missing key components");
                failed++;
            }

            // 10. Test Dashboard Statistics Aggregator
            DashboardService dashboardService = new DashboardService();
            Map<String, Integer> stats = dashboardService.getDashboardStatistics();
            if (stats.get("totalComplaints") > 0 && stats.get("totalCases") > 0 && stats.get("totalEvidence") > 0) {
                System.out.println("[PASS] 10. Dashboard Telemetry Statistics: " + stats);
                passed++;
            } else {
                System.err.println("[FAIL] 10. Dashboard statistics aggregation failed");
                failed++;
            }

        } catch (Exception e) {
            e.printStackTrace();
            failed++;
        }

        System.out.println("=================================================");
        System.out.println("TEST RESULTS: " + passed + " PASSED, " + failed + " FAILED");
        System.out.println("=================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
