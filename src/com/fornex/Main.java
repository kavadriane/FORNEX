package com.fornex;

import com.fornex.ui.LoginFrame;
import com.fornex.util.DatabaseConnection;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main application entry point for FORNEX:
 * Cyber Crime Investigation & Evidence Management System.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("========================================================================");
        System.out.println("  FORNEX - Cyber Crime Investigation & Evidence Management System");
        System.out.println("  Object Oriented Programming using Java College Project");
        System.out.println("========================================================================");

        // Pre-initialize database connection and tables
        try {
            DatabaseConnection.getConnection();
            System.out.println("[FORNEX] Database initialization verified.");
        } catch (Exception e) {
            System.err.println("[FORNEX] Database warning: " + e.getMessage());
        }

        // Configure system UI Look & Feel and launch Desktop GUI Window
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setLocationRelativeTo(null);
                loginFrame.setVisible(true);
                loginFrame.setAlwaysOnTop(true);
                loginFrame.toFront();
                loginFrame.requestFocus();
                loginFrame.setAlwaysOnTop(false);

                System.out.println("========================================================================");
                System.out.println("  [FORNEX UI] Desktop GUI window opened successfully!");
                System.out.println("  Window Title: 'FORNEX - Secure Law Enforcement Login'");
                System.out.println("  Tip: If it opened behind other windows, press Alt+Tab or check");
                System.out.println("       your Windows taskbar for the Java icon.");
                System.out.println("========================================================================");
            } catch (Throwable t) {
                System.err.println("[FORNEX UI ERROR] Failed to display GUI window:");
                t.printStackTrace();
            }
        });
    }
}
