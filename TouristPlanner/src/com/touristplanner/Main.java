package com.touristplanner;

import com.touristplanner.ui.LoginFrame;

import javax.swing.*;

/**
 * Online Tourist Planner — Main Entry Point
 *
 * How to run in Eclipse:
 * 1. Import as existing Eclipse project (File → Import → Existing Projects into
 * Workspace)
 * 2. Add mysql-connector-j-8.3.0.jar to the project Build Path (already in
 * .classpath)
 * 3. Run sql/schema.sql in MySQL Workbench
 * 4. Run this class as a Java Application
 *
 * Default credentials:
 * Admin → username: admin password: admin123
 * Users → register from the Login screen
 */
public class Main {

    public static void main(String[] args) {
        // Use system look-and-feel for better native rendering
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // Launch on EDT
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
