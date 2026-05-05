package com.touristplanner.ui.admin;

import com.touristplanner.model.Package;
import com.touristplanner.model.Schedule;
import com.touristplanner.model.Vehicle;
import com.touristplanner.service.PackageService;
import com.touristplanner.service.VehicleService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

public class SchedulePanel extends JPanel {

    private final PackageService pkgService = new PackageService();
    private final VehicleService vehService = new VehicleService();

    private DefaultTableModel tableModel;
    private JTable table;

    private JComboBox<Package> pkgCombo;
    private JComboBox<Vehicle> vehCombo;
    private JTextField startField, endField;

    public SchedulePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(22, 38, 65));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        buildUI();
        loadSchedules();
    }

    private void buildUI() {
        // Schedule table
        String[] cols = { "ID", "Package", "Vehicle", "Start Date", "End Date", "Status" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Scheduling form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(28, 48, 80));
        form.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(80, 120, 200)),
                "Schedule a Package", 0, 0,
                new Font("Segoe UI", Font.BOLD, 13), new Color(200, 220, 255)));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 10, 7, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        pkgCombo = new JComboBox<>();
        styleCombo(pkgCombo);
        vehCombo = new JComboBox<>();
        styleCombo(vehCombo);
        startField = tf("yyyy-MM-dd");
        endField = tf("yyyy-MM-dd");

        List<Package> pkgs = pkgService.getAllPackages();
        for (Package p : pkgs)
            pkgCombo.addItem(p);

        List<Vehicle> vehs = vehService.getAllVehicles();
        for (Vehicle v : vehs)
            vehCombo.addItem(v);

        g.gridx = 0;
        g.gridy = 0;
        form.add(fl("Package:"), g);
        g.gridx = 1;
        form.add(pkgCombo, g);
        g.gridx = 0;
        g.gridy = 1;
        form.add(fl("Vehicle:"), g);
        g.gridx = 1;
        form.add(vehCombo, g);
        g.gridx = 0;
        g.gridy = 2;
        form.add(fl("Start Date (yyyy-MM-dd):"), g);
        g.gridx = 1;
        form.add(startField, g);
        g.gridx = 0;
        g.gridy = 3;
        form.add(fl("End Date (yyyy-MM-dd):"), g);
        g.gridx = 1;
        form.add(endField, g);

        JPanel btns = new JPanel(new FlowLayout());
        btns.setOpaque(false);
        JButton schedBtn = btn("Schedule", new Color(50, 180, 100));
        JButton refreshBtn = btn("Refresh Table", new Color(50, 140, 220));
        schedBtn.addActionListener(e -> schedulePackage());
        refreshBtn.addActionListener(e -> loadSchedules());
        btns.add(schedBtn);
        btns.add(refreshBtn);
        g.gridx = 0;
        g.gridy = 4;
        g.gridwidth = 2;
        form.add(btns, g);

        add(form, BorderLayout.SOUTH);
    }

    private void schedulePackage() {
        Package pkg = (Package) pkgCombo.getSelectedItem();
        Vehicle veh = (Vehicle) vehCombo.getSelectedItem();
        if (pkg == null || veh == null) {
            error("Select package and vehicle.");
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = new Date(sdf.parse(startField.getText().trim()).getTime());
            Date end = new Date(sdf.parse(endField.getText().trim()).getTime());

            String error = pkgService.schedulePackage(pkg.getId(), veh.getId(), start, end);
            if (error == null) {
                info("Package scheduled successfully!");
                startField.setText("");
                endField.setText("");
                loadSchedules();
            } else {
                error(error);
            }
        } catch (Exception ex) {
            error("Invalid date format. Use yyyy-MM-dd (e.g. 2025-12-25).");
        }
    }

    private void loadSchedules() {
        tableModel.setRowCount(0);
        for (Schedule s : pkgService.getAllSchedules()) {
            tableModel.addRow(new Object[] { s.getId(), s.getPackageName(), s.getVehicleType(),
                    s.getStartDate(), s.getEndDate(), s.getStatus() });
        }
    }

    // ---- Helpers ----
    private JTextField tf(String hint) {
        JTextField f = new JTextField(hint, 16);
        f.setForeground(new Color(120, 140, 180));
        f.setBackground(new Color(40, 65, 110));
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (f.getText().equals(hint)) {
                    f.setText("");
                    f.setForeground(Color.WHITE);
                }
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(hint);
                    f.setForeground(new Color(120, 140, 180));
                }
            }
        });
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 120, 200)), new EmptyBorder(3, 6, 3, 6)));
        return f;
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

    @SuppressWarnings("unchecked")
    private void styleCombo(JComboBox c) {
        c.setBackground(new Color(40, 65, 110));
        c.setForeground(Color.WHITE);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private JLabel fl(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(new Color(200, 220, 255));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JButton btn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return b;
    }

    private void info(String m) {
        JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String m) {
        JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
