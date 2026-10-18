package com.fornex.dao;

import com.fornex.model.Evidence;
import com.fornex.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Digital Evidence entities.
 */
public class EvidenceDAO {

    public List<Evidence> getAllEvidence() {
        List<Evidence> list = new ArrayList<>();
        String sql = "SELECT * FROM evidence ORDER BY date_collected DESC, evidence_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToEvidence(rs));
            }
        } catch (SQLException e) {
            System.err.println("[EvidenceDAO] getAllEvidence: " + e.getMessage());
        }
        return list;
    }

    public List<Evidence> getEvidenceByCaseId(String caseId) {
        List<Evidence> list = new ArrayList<>();
        String sql = "SELECT * FROM evidence WHERE case_id = ? ORDER BY date_collected DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEvidence(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[EvidenceDAO] getEvidenceByCaseId: " + e.getMessage());
        }
        return list;
    }

    public Evidence findById(String evidenceId) {
        String sql = "SELECT * FROM evidence WHERE evidence_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, evidenceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEvidence(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[EvidenceDAO] findById: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(Evidence ev) {
        String sql = "INSERT INTO evidence (evidence_id, case_id, evidence_type, description, source, " +
                     "date_collected, collected_by, evidence_status, hash_value, remarks) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ev.getEvidenceId());
            ps.setString(2, ev.getCaseId());
            ps.setString(3, ev.getEvidenceType());
            ps.setString(4, ev.getDescription());
            ps.setString(5, ev.getSource());
            ps.setString(6, ev.getDateCollected());
            ps.setString(7, ev.getCollectedBy());
            ps.setString(8, ev.getEvidenceStatus());
            ps.setString(9, ev.getHashValue());
            ps.setString(10, ev.getRemarks());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[EvidenceDAO] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatus(String evidenceId, String newStatus) {
        String sql = "UPDATE evidence SET evidence_status = ? WHERE evidence_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, evidenceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[EvidenceDAO] updateStatus: " + e.getMessage());
            return false;
        }
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM evidence";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[EvidenceDAO] getTotalCount: " + e.getMessage());
        }
        return 0;
    }

    public String generateNextId() {
        String sql = "SELECT evidence_id FROM evidence ORDER BY evidence_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int maxNum = 3000;
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null) {
                    String numPart = id.replaceAll("[^0-9]", "");
                    if (!numPart.isEmpty()) {
                        int num = Integer.parseInt(numPart);
                        if (num > maxNum) maxNum = num;
                    }
                }
            }
            return String.format("EVD-%04d", maxNum + 1);
        } catch (Exception ignored) {
        }
        return "EVD-3003";
    }

    private Evidence mapResultSetToEvidence(ResultSet rs) throws SQLException {
        Evidence ev = new Evidence(
                rs.getString("evidence_id"),
                rs.getString("case_id"),
                rs.getString("evidence_type"),
                rs.getString("description"),
                rs.getString("source"),
                rs.getString("date_collected"),
                rs.getString("collected_by"),
                rs.getString("evidence_status")
        );
        ev.setHashValue(rs.getString("hash_value"));
        ev.setRemarks(rs.getString("remarks"));
        return ev;
    }
}
