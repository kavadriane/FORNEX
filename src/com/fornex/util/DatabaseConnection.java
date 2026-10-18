package com.fornex.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Centralized JDBC Database Connection Manager.
 * Supports:
 * - Primary target: MySQL (fornex_db)
 * - Automatic fallback: SQLite embedded (if MySQL service is offline or not installed on test PC)
 * - Automatic Table Schema creation & Sample Data Seeding
 */
public class DatabaseConnection {

    private static Connection connection = null;
    private static String activeDbType = "UNKNOWN";
    private static String connectionStatusMessage = "Not connected";
    private static boolean mysqlUnavailable = false;

    private static final String DEFAULT_MYSQL_URL = "jdbc:mysql://localhost:3306/fornex_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_MYSQL_USER = "root";
    private static final String DEFAULT_MYSQL_PASSWORD = "";

    public static synchronized Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }

        // Load configuration properties if present
        Properties props = new Properties();
        File propFile = new File("db.properties");
        if (propFile.exists()) {
            try (InputStream in = new FileInputStream(propFile)) {
                props.load(in);
            } catch (Exception ignored) {
            }
        }

        String prefType = props.getProperty("db.type", "mysql").trim().toLowerCase();
        String mysqlUrl = props.getProperty("db.url", DEFAULT_MYSQL_URL);
        String mysqlUser = props.getProperty("db.user", DEFAULT_MYSQL_USER);
        String mysqlPass = props.getProperty("db.password", DEFAULT_MYSQL_PASSWORD);

        // Try MySQL first if preferred and not previously marked unavailable
        if ("mysql".equals(prefType) && !mysqlUnavailable) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPass);
                activeDbType = "MySQL (fornex_db)";
                connectionStatusMessage = "Connected to MySQL (" + mysqlUrl.split("\\?")[0] + ")";
                System.out.println("[FORNEX DB] Successfully connected to MySQL database: fornex_db");
                initializeTables();
                return connection;
            } catch (Exception e) {
                mysqlUnavailable = true;
                System.err.println("[FORNEX DB] Notice: MySQL server unavailable on this host (" + e.getMessage() + ").");
                System.err.println("[FORNEX DB] Seamlessly switched to persistent standalone SQLite database (db/fornex.db).");
            }
        }

        // Fallback or explicit SQLite mode
        try {
            Class.forName("org.sqlite.JDBC");
            File dbDir = new File("db");
            if (!dbDir.exists()) {
                dbDir.mkdirs();
            }
            String sqliteUrl = "jdbc:sqlite:db/fornex.db";
            connection = DriverManager.getConnection(sqliteUrl);
            boolean firstInit = "UNKNOWN".equals(activeDbType);
            activeDbType = "SQLite (Standalone Mode)";
            connectionStatusMessage = "Connected to Standalone Database (db/fornex.db)";
            if (firstInit) {
                System.out.println("[FORNEX DB] Successfully connected to Standalone Database: db/fornex.db");
                initializeTables();
            }
            return connection;
        } catch (Exception e) {
            connectionStatusMessage = "Connection Error: " + e.getMessage();
            throw new SQLException("Failed to establish database connection: " + e.getMessage(), e);
        }
    }

    public static String getActiveDbType() {
        return activeDbType;
    }

    public static String getConnectionStatusMessage() {
        return connectionStatusMessage;
    }

    /**
     * Initializes all required database tables and seeds demo data if empty.
     */
    public static void initializeTables() {
        try (Statement stmt = connection.createStatement()) {

            // 1. Users Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY " + (activeDbType.contains("MySQL") ? "AUTO_INCREMENT" : "AUTOINCREMENT") + ", " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(100) NOT NULL, " +
                "full_name VARCHAR(100) NOT NULL, " +
                "role VARCHAR(20) NOT NULL, " +
                "email VARCHAR(100), " +
                "phone VARCHAR(30), " +
                "created_at VARCHAR(30)" +
                ")"
            );

            // 2. Investigators Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS investigators (" +
                "investigator_id VARCHAR(20) PRIMARY KEY, " +
                "user_id INTEGER, " +
                "name VARCHAR(100) NOT NULL, " +
                "department VARCHAR(100), " +
                "specialization VARCHAR(100), " +
                "contact VARCHAR(30), " +
                "email VARCHAR(100), " +
                "availability VARCHAR(20) DEFAULT 'Available', " +
                "assigned_cases_count INTEGER DEFAULT 0" +
                ")"
            );

            // 3. Complaints Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS complaints (" +
                "complaint_id VARCHAR(20) PRIMARY KEY, " +
                "complainant_name VARCHAR(100) NOT NULL, " +
                "contact VARCHAR(30), " +
                "email VARCHAR(100), " +
                "complaint_type VARCHAR(50), " +
                "description TEXT, " +
                "incident_date VARCHAR(30), " +
                "location VARCHAR(100), " +
                "submitted_date VARCHAR(30), " +
                "status VARCHAR(30) DEFAULT 'Pending'" +
                ")"
            );

            // 4. Cases Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS cases (" +
                "case_id VARCHAR(20) PRIMARY KEY, " +
                "complaint_id VARCHAR(20), " +
                "case_title VARCHAR(150) NOT NULL, " +
                "case_type VARCHAR(50), " +
                "description TEXT, " +
                "assigned_investigator_id VARCHAR(20), " +
                "assigned_investigator_name VARCHAR(100), " +
                "date_opened VARCHAR(30), " +
                "priority VARCHAR(20) DEFAULT 'Medium', " +
                "status VARCHAR(30) DEFAULT 'Pending', " +
                "last_updated VARCHAR(30)" +
                ")"
            );

            // 5. Evidence Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS evidence (" +
                "evidence_id VARCHAR(20) PRIMARY KEY, " +
                "case_id VARCHAR(20) NOT NULL, " +
                "evidence_type VARCHAR(50), " +
                "description TEXT, " +
                "source VARCHAR(150), " +
                "date_collected VARCHAR(30), " +
                "collected_by VARCHAR(100), " +
                "evidence_status VARCHAR(30) DEFAULT 'Collected', " +
                "hash_value VARCHAR(100), " +
                "remarks TEXT" +
                ")"
            );

            // 6. Reports Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS reports (" +
                "report_id VARCHAR(20) PRIMARY KEY, " +
                "case_id VARCHAR(20) NOT NULL, " +
                "generated_by VARCHAR(100), " +
                "generated_date VARCHAR(30), " +
                "report_content TEXT" +
                ")"
            );

            // Seed initial sample data if users table is empty
            seedInitialData(stmt);

        } catch (SQLException e) {
            System.err.println("[FORNEX DB] Table initialization error: " + e.getMessage());
        }
    }

    private static void seedInitialData(Statement stmt) {
        try {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("[FORNEX DB] Seeding sample data for demonstration...");

                // 1. Seed Users (Admin, Officer, Investigator)
                // Using both plain and SHA-256 for demo safety
                stmt.executeUpdate("INSERT INTO users (username, password, full_name, role, email, phone, created_at) VALUES " +
                        "('admin', 'admin123', 'Director Rajesh Sharma', 'ADMIN', 'admin@cybercrime.gov.in', '+91 9876543210', '2026-09-01'), " +
                        "('officer', 'officer123', 'Inspector Neha Verma', 'OFFICER', 'officer@cybercrime.gov.in', '+91 9811122233', '2026-09-02'), " +
                        "('investigator', 'investigator123', 'Forensic Agent Vikram Rao', 'INVESTIGATOR', 'vikram.rao@cybercrime.gov.in', '+91 9944556677', '2026-09-03')");

                // 2. Seed Investigators
                stmt.executeUpdate("INSERT INTO investigators (investigator_id, user_id, name, department, specialization, contact, email, availability, assigned_cases_count) VALUES " +
                        "('INV-001', 3, 'Agent Vikram Rao', 'Cyber Forensics Lab', 'Cryptanalysis & Malware', '+91 9944556677', 'vikram.rao@cybercrime.gov.in', 'Available', 1), " +
                        "('INV-002', NULL, 'Dr. Aisha Khan', 'Digital Evidence Unit', 'Financial Fraud & OSINT', '+91 9822334455', 'aisha.khan@cybercrime.gov.in', 'Available', 0), " +
                        "('INV-003', NULL, 'Officer David Miller', 'Network Defense Taskforce', 'IP Tracing & Server Intrusion', '+91 9733445566', 'david.miller@cybercrime.gov.in', 'On Duty', 1)");

                // 3. Seed Complaints
                stmt.executeUpdate("INSERT INTO complaints (complaint_id, complainant_name, contact, email, complaint_type, description, incident_date, location, submitted_date, status) VALUES " +
                        "('CMP-1001', 'Rohan Mehta', '+91 9898989898', 'rohan.mehta@gmail.com', 'Online Fraud', 'Unauthorized transfer of ₹1,50,000 via suspicious banking phishing link received on SMS.', '2026-09-10', 'Mumbai, MH', '2026-09-11', 'Case Created'), " +
                        "('CMP-1002', 'Pooja Sundaram', '+91 9777888999', 'pooja.sundaram@outlook.com', 'Identity Theft', 'Cloned Instagram and LinkedIn accounts soliciting funds from relatives.', '2026-09-15', 'Bengaluru, KA', '2026-09-16', 'Verified'), " +
                        "('CMP-1003', 'Apex Healthcare Ltd', '+91 9123456789', 'admin@apexhealth.in', 'Hacking', 'Ransomware infection detected on pathology server demanding 2 BTC.', '2026-09-20', 'New Delhi, DL', '2026-09-21', 'Pending')");

                // 4. Seed Cases
                stmt.executeUpdate("INSERT INTO cases (case_id, complaint_id, case_title, case_type, description, assigned_investigator_id, assigned_investigator_name, date_opened, priority, status, last_updated) VALUES " +
                        "('CAS-2001', 'CMP-1001', 'Phishing Syndicate - Unauthorized Bank Transfer', 'Financial Fraud', 'Investigating fake payment gateway domain and mule bank account transactions.', 'INV-001', 'Agent Vikram Rao', '2026-09-12', 'High', 'Under Investigation', '2026-09-22')");

                // 5. Seed Evidence
                stmt.executeUpdate("INSERT INTO evidence (evidence_id, case_id, evidence_type, description, source, date_collected, collected_by, evidence_status, hash_value, remarks) VALUES " +
                        "('EVD-3001', 'CAS-2001', 'Screenshot', 'Screenshot of fraudulent SMS text with bit.ly phishing link.', 'Victims Mobile Device', '2026-09-12', 'Inspector Neha Verma', 'Verified', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 'Authenticity verified with telecommunications provider'), " +
                        "('EVD-3002', 'CAS-2001', 'Transaction Record', 'Bank statement showing NEFT transaction to mule account ending in 4412.', 'HDFC Bank Vigilance Dept', '2026-09-13', 'Agent Vikram Rao', 'Under Analysis', 'd8578edf8458ce06fbc5bb76a58c5ca4', 'Account frozen upon police request')");

                System.out.println("[FORNEX DB] Sample data successfully seeded.");
            }
        } catch (SQLException e) {
            System.err.println("[FORNEX DB] Data seeding error: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException ignored) {
            }
        }
    }
}
