package com.touristplanner.ui.admin;

import com.touristplanner.model.User;
import com.touristplanner.ui.LoginFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private final User admin;

    public AdminDashboard(User admin) {
        this.admin = admin;
        setTitle("Admin Dashboard — " + admin.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 680);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(18, 32, 55));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(10, 22, 45));
        topBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("✈  Tourist Planner — Admin Panel", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(255, 204, 0));
        topBar.add(title, BorderLayout.WEST);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTop.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, " + admin.getFullName());
        welcome.setForeground(new Color(180, 210, 255));
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton logout = new JButton("Logout");
        logout.setBackground(new Color(200, 60, 60));
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        rightTop.add(welcome);
        rightTop.add(logout);
        topBar.add(rightTop, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(new Color(28, 48, 80));
        tabs.setForeground(Color.WHITE);

        tabs.addTab("🚌 Vehicles", new VehicleManagementPanel());
        tabs.addTab("📦 Packages", new PackageManagementPanel());
        tabs.addTab("📅 Schedules", new SchedulePanel());
        tabs.addTab("📊 Reports", new ReportPanel());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }
}
