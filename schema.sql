-- ====================================================================
-- FORNEX – Cyber Crime Investigation & Evidence Management System
-- Database Setup Script (MySQL)
-- Database Name: fornex_db
-- ====================================================================

CREATE DATABASE IF NOT EXISTS fornex_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fornex_db;

-- 1. Users Table (Supports Admin, Officer, Investigator roles)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(30),
    created_at VARCHAR(30)
) ENGINE=InnoDB;

-- 2. Investigators Table
CREATE TABLE IF NOT EXISTS investigators (
    investigator_id VARCHAR(20) PRIMARY KEY,
    user_id INT NULL,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    specialization VARCHAR(100),
    contact VARCHAR(30),
    email VARCHAR(100),
    availability VARCHAR(20) DEFAULT 'Available',
    assigned_cases_count INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 3. Complaints Table
CREATE TABLE IF NOT EXISTS complaints (
    complaint_id VARCHAR(20) PRIMARY KEY,
    complainant_name VARCHAR(100) NOT NULL,
    contact VARCHAR(30) NOT NULL,
    email VARCHAR(100),
    complaint_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    incident_date VARCHAR(30),
    location VARCHAR(100),
    submitted_date VARCHAR(30),
    status VARCHAR(30) DEFAULT 'Pending'
) ENGINE=InnoDB;

-- 4. Cases Table
CREATE TABLE IF NOT EXISTS cases (
    case_id VARCHAR(20) PRIMARY KEY,
    complaint_id VARCHAR(20) NULL,
    case_title VARCHAR(150) NOT NULL,
    case_type VARCHAR(50) NOT NULL,
    description TEXT,
    assigned_investigator_id VARCHAR(20) NULL,
    assigned_investigator_name VARCHAR(100),
    date_opened VARCHAR(30),
    priority VARCHAR(20) DEFAULT 'Medium',
    status VARCHAR(30) DEFAULT 'Pending',
    last_updated VARCHAR(30),
    FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id) ON DELETE SET NULL,
    FOREIGN KEY (assigned_investigator_id) REFERENCES investigators(investigator_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 5. Evidence Table
CREATE TABLE IF NOT EXISTS evidence (
    evidence_id VARCHAR(20) PRIMARY KEY,
    case_id VARCHAR(20) NOT NULL,
    evidence_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    source VARCHAR(150) NOT NULL,
    date_collected VARCHAR(30),
    collected_by VARCHAR(100),
    evidence_status VARCHAR(30) DEFAULT 'Collected',
    hash_value VARCHAR(100),
    remarks TEXT,
    FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Reports Table
CREATE TABLE IF NOT EXISTS reports (
    report_id VARCHAR(20) PRIMARY KEY,
    case_id VARCHAR(20) NOT NULL,
    generated_by VARCHAR(100),
    generated_date VARCHAR(30),
    report_content TEXT,
    FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ====================================================================
-- SAMPLE DATA INSERTION (For College Demo & Viva)
-- ====================================================================

-- Users (admin123, officer123, investigator123)
INSERT INTO users (username, password, full_name, role, email, phone, created_at) VALUES 
('admin', 'admin123', 'Director Rajesh Sharma', 'ADMIN', 'admin@cybercrime.gov.in', '+91 9876543210', '2026-09-01'),
('officer', 'officer123', 'Inspector Neha Verma', 'OFFICER', 'officer@cybercrime.gov.in', '+91 9811122233', '2026-09-02'),
('investigator', 'investigator123', 'Forensic Agent Vikram Rao', 'INVESTIGATOR', 'vikram.rao@cybercrime.gov.in', '+91 9944556677', '2026-09-03')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);

-- Investigators
INSERT INTO investigators (investigator_id, user_id, name, department, specialization, contact, email, availability, assigned_cases_count) VALUES 
('INV-001', 3, 'Agent Vikram Rao', 'Cyber Forensics Lab', 'Cryptanalysis & Malware', '+91 9944556677', 'vikram.rao@cybercrime.gov.in', 'Available', 1),
('INV-002', NULL, 'Dr. Aisha Khan', 'Digital Evidence Unit', 'Financial Fraud & OSINT', '+91 9822334455', 'aisha.khan@cybercrime.gov.in', 'Available', 0),
('INV-003', NULL, 'Officer David Miller', 'Network Defense Taskforce', 'IP Tracing & Server Intrusion', '+91 9733445566', 'david.miller@cybercrime.gov.in', 'On Duty', 1)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- Complaints
INSERT INTO complaints (complaint_id, complainant_name, contact, email, complaint_type, description, incident_date, location, submitted_date, status) VALUES 
('CMP-1001', 'Rohan Mehta', '+91 9898989898', 'rohan.mehta@gmail.com', 'Online Fraud', 'Unauthorized transfer of ₹1,50,000 via suspicious banking phishing link received on SMS.', '2026-09-10', 'Mumbai, MH', '2026-09-11', 'Case Created'),
('CMP-1002', 'Pooja Sundaram', '+91 9777888999', 'pooja.sundaram@outlook.com', 'Identity Theft', 'Cloned Instagram and LinkedIn accounts soliciting funds from relatives.', '2026-09-15', 'Bengaluru, KA', '2026-09-16', 'Verified'),
('CMP-1003', 'Apex Healthcare Ltd', '+91 9123456789', 'admin@apexhealth.in', 'Hacking', 'Ransomware infection detected on pathology server demanding 2 BTC.', '2026-09-20', 'New Delhi, DL', '2026-09-21', 'Pending')
ON DUPLICATE KEY UPDATE complainant_name=VALUES(complainant_name);

-- Cases
INSERT INTO cases (case_id, complaint_id, case_title, case_type, description, assigned_investigator_id, assigned_investigator_name, date_opened, priority, status, last_updated) VALUES 
('CAS-2001', 'CMP-1001', 'Phishing Syndicate - Unauthorized Bank Transfer', 'Financial Fraud', 'Investigating fake payment gateway domain and mule bank account transactions.', 'INV-001', 'Agent Vikram Rao', '2026-09-12', 'High', 'Under Investigation', '2026-09-22')
ON DUPLICATE KEY UPDATE case_title=VALUES(case_title);

-- Evidence
INSERT INTO evidence (evidence_id, case_id, evidence_type, description, source, date_collected, collected_by, evidence_status, hash_value, remarks) VALUES 
('EVD-3001', 'CAS-2001', 'Screenshot', 'Screenshot of fraudulent SMS text with bit.ly phishing link.', 'Victims Mobile Device', '2026-09-12', 'Inspector Neha Verma', 'Verified', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 'Authenticity verified with telecommunications provider'),
('EVD-3002', 'CAS-2001', 'Transaction Record', 'Bank statement showing NEFT transaction to mule account ending in 4412.', 'HDFC Bank Vigilance Dept', '2026-09-13', 'Agent Vikram Rao', 'Under Analysis', 'd8578edf8458ce06fbc5bb76a58c5ca4', 'Account frozen upon police request')
ON DUPLICATE KEY UPDATE description=VALUES(description);
