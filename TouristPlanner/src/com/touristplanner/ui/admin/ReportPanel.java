package com.touristplanner.ui.admin;

import com.touristplanner.service.ReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    private DefaultTableModel revenueModel, vehicleModel;

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(22, 38, 65));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        buildUI();
        loadReports();
    }

    private void buildUI() {
        // Total revenue header
        JLabel totalLabel = new JLabel("Revenue & Performance Analytics", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(new Color(255, 204, 0));
        totalLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(totalLabel, BorderLayout.NORTH);

        // Split pane: revenue table / vehicle table
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                buildRevenueSection(), buildVehicleSection());
        split.setDividerLocation(280);
        split.setOpaque(false);
        split.setBackground(new Color(22, 38, 65));
        add(split, BorderLayout.CENTER);

        // Refresh
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        JButton refresh = new JButton("🔄 Refresh");
        refresh.setBackground(new Color(50, 140, 220));
        refresh.setForeground(Color.WHITE);
        refresh.setFocusPainted(false);
        refresh.setBorderPainted(false);
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refresh.addActionListener(e -> loadReports());
        bottom.add(refresh);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel buildRevenueSection() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBackground(new Color(22, 38, 65));
        JLabel lbl = new JLabel("  📦 Revenue by Package", SwingConstants.LEFT);
        lbl.setForeground(new Color(255, 204, 0));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        p.add(lbl, BorderLayout.NORTH);

        String[] cols = { "Package Name", "Bookings", "Total Persons", "Revenue (₹)" };
        revenueModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(revenueModel);
        styleTable(t);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildVehicleSection() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBackground(new Color(22, 38, 65));
        JLabel lbl = new JLabel("  🚌 Vehicle Engagement", SwingConstants.LEFT);
        lbl.setForeground(new Color(255, 204, 0));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        p.add(lbl, BorderLayout.NORTH);

        String[] cols = { "Vehicle Type", "Total Trips", "Days Engaged" };
        vehicleModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(vehicleModel);
        styleTable(t);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private void loadReports() {
        // Revenue
        revenueModel.setRowCount(0);
        double grandTotal = 0;
        for (Object[] row : reportService.getRevenueByPackage()) {
            grandTotal += (double) row[3];
            revenueModel.addRow(new Object[] { row[0], row[1], row[2], String.format("₹%.2f", row[3]) });
        }
        revenueModel.addRow(new Object[] { "TOTAL", "", "", String.format("₹%.2f", grandTotal) });

        // Vehicle engagement
        vehicleModel.setRowCount(0);
        for (Object[] row : reportService.getVehicleEngagement()) {
            vehicleModel.addRow(row);
        }
    }

    private void styleTable(JTable t) {
        t.setBackground(new Color(28, 48, 80));
        t.setForeground(Color.WHITE);
        t.setGridColor(new Color(60, 90, 140));
        t.setRowHeight(24);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setBackground(new Color(18, 32, 55));
        t.getTableHeader().setForeground(new Color(255, 204, 0));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    }
}
