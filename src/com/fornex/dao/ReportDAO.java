package com.fornex.dao;

import com.fornex.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object for generated Investigation Reports.
 */
public class ReportDAO {

    public boolean saveReport(String reportId, String caseId, String generatedBy, String date, String content) {
        String sql = "INSERT INTO reports (report_id, case_id, generated_by, generated_date, report_content) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reportId);
            ps.setString(2, caseId);
            ps.setString(3, generatedBy);
            ps.setString(4, date);
            ps.setString(5, content);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ReportDAO] saveReport: " + e.getMessage());
            return false;
        }
    }

    public String generateNextId() {
        String sql = "SELECT report_id FROM reports ORDER BY report_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int maxNum = 5000;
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
            return String.format("REP-%04d", maxNum + 1);
        } catch (Exception ignored) {
        }
        return "REP-5001";
    }
}
