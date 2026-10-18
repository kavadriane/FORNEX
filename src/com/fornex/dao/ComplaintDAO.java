package com.fornex.dao;

import com.fornex.model.Complaint;
import com.fornex.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Complaint entities.
 */
public class ComplaintDAO {

    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT * FROM complaints ORDER BY submitted_date DESC, complaint_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] getAllComplaints: " + e.getMessage());
        }
        return list;
    }

    public Complaint findById(String complaintId) {
        String sql = "SELECT * FROM complaints WHERE complaint_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToComplaint(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] findById: " + e.getMessage());
        }
        return null;
    }

    public List<Complaint> searchComplaints(String keyword) {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT * FROM complaints WHERE LOWER(complaint_id) LIKE ? OR LOWER(complainant_name) LIKE ? " +
                     "OR LOWER(complaint_type) LIKE ? OR LOWER(location) LIKE ? OR LOWER(status) LIKE ? " +
                     "ORDER BY submitted_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.toLowerCase().trim() + "%";
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToComplaint(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] searchComplaints: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(Complaint c) {
        String sql = "INSERT INTO complaints (complaint_id, complainant_name, contact, email, complaint_type, description, incident_date, location, submitted_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getComplaintId());
            ps.setString(2, c.getComplainantName());
            ps.setString(3, c.getContact());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getComplaintType());
            ps.setString(6, c.getDescription());
            ps.setString(7, c.getIncidentDate());
            ps.setString(8, c.getLocation());
            ps.setString(9, c.getSubmittedDate());
            ps.setString(10, c.getStatus());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatus(String complaintId, String newStatus) {
        String sql = "UPDATE complaints SET status = ? WHERE complaint_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, complaintId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] updateStatus: " + e.getMessage());
            return false;
        }
    }

    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM complaints";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] getTotalCount: " + e.getMessage());
        }
        return 0;
    }

    public int getPendingCount() {
        String sql = "SELECT COUNT(*) FROM complaints WHERE LOWER(status) = 'pending'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] getPendingCount: " + e.getMessage());
        }
        return 0;
    }

    public String generateNextId() {
        String sql = "SELECT complaint_id FROM complaints ORDER BY complaint_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int maxNum = 1000;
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
            return String.format("CMP-%04d", maxNum + 1);
        } catch (Exception ignored) {
        }
        return "CMP-1004";
    }

    private Complaint mapResultSetToComplaint(ResultSet rs) throws SQLException {
        return new Complaint(
                rs.getString("complaint_id"),
                rs.getString("complainant_name"),
                rs.getString("contact"),
                rs.getString("email"),
                rs.getString("complaint_type"),
                rs.getString("description"),
                rs.getString("incident_date"),
                rs.getString("location"),
                rs.getString("submitted_date"),
                rs.getString("status")
        );
    }
}
