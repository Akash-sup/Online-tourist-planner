package com.touristplanner.ui.admin;

import com.touristplanner.model.Vehicle;
import com.touristplanner.service.VehicleService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehicleManagementPanel extends JPanel {

    private final VehicleService service = new VehicleService();
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Vehicle> vehicles;

    // Form fields
    private JTextField typeField, capField, mileageField, chargeField, miscField;

    public VehicleManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(22, 38, 65));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        buildUI();
        loadData();
    }

    private void buildUI() {
        // Table
        String[] cols = { "ID", "Type", "Capacity", "Mileage (km/L)", "Charge/km (₹)", "Misc Charges (₹)" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(28, 48, 80));
        form.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(80, 120, 200)),
                "Vehicle Details", 0, 0,
                new Font("Segoe UI", Font.BOLD, 13), new Color(200, 220, 255)));
        form.setPreferredSize(new Dimension(300, 0));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 10, 6, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        typeField = new JTextField(16);
        styleField(typeField);
        capField = new JTextField(16);
        styleField(capField);
        mileageField = new JTextField(16);
        styleField(mileageField);
        chargeField = new JTextField(16);
        styleField(chargeField);
        miscField = new JTextField(16);
        styleField(miscField);

        String[] labels = { "Vehicle Type:", "Capacity:", "Mileage:", "Charge/km (₹):", "Misc Charges (₹):" };
        JTextField[] fields = { typeField, capField, mileageField, chargeField, miscField };
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            form.add(formLabel(labels[i]), g);
            g.gridx = 1;
            form.add(fields[i], g);
        }

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setOpaque(false);
        JButton addBtn = btn("Add", new Color(50, 180, 100));
        JButton updBtn = btn("Update", new Color(50, 140, 220));
        JButton delBtn = btn("Delete", new Color(200, 60, 60));
        JButton clrBtn = btn("Clear", new Color(120, 120, 120));

        addBtn.addActionListener(e -> addVehicle());
        updBtn.addActionListener(e -> updateVehicle());
        delBtn.addActionListener(e -> deleteVehicle());
        clrBtn.addActionListener(e -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updBtn);
        btnPanel.add(delBtn);
        btnPanel.add(clrBtn);
        g.gridx = 0;
        g.gridy = labels.length;
        g.gridwidth = 2;
        form.add(btnPanel, g);

        add(form, BorderLayout.EAST);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        vehicles = service.getAllVehicles();
        for (Vehicle v : vehicles) {
            tableModel.addRow(new Object[] { v.getId(), v.getVehicleType(), v.getCapacity(),
                    v.getMileage(), v.getChargePerKm(), v.getMiscCharges() });
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        Vehicle v = vehicles.get(row);
        typeField.setText(v.getVehicleType());
        capField.setText(String.valueOf(v.getCapacity()));
        mileageField.setText(String.valueOf(v.getMileage()));
        chargeField.setText(String.valueOf(v.getChargePerKm()));
        miscField.setText(String.valueOf(v.getMiscCharges()));
    }

    private void addVehicle() {
        Vehicle v = buildFromForm();
        if (v == null)
            return;
        if (service.addVehicle(v)) {
            loadData();
            clearForm();
            info("Vehicle added!");
        } else
            error("Failed to add vehicle.");
    }

    private void updateVehicle() {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Select a vehicle to update.");
            return;
        }
        Vehicle v = buildFromForm();
        if (v == null)
            return;
        v.setId(vehicles.get(row).getId());
        if (service.updateVehicle(v)) {
            loadData();
            clearForm();
            info("Vehicle updated!");
        } else
            error("Failed to update vehicle.");
    }

    private void deleteVehicle() {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Select a vehicle to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this vehicle?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;
        if (service.deleteVehicle(vehicles.get(row).getId())) {
            loadData();
            clearForm();
            info("Vehicle deleted.");
        } else
            error("Cannot delete — vehicle may be used in schedules.");
    }

    private Vehicle buildFromForm() {
        try {
            String type = typeField.getText().trim();
            if (type.isEmpty()) {
                error("Vehicle type is required.");
                return null;
            }
            int cap = Integer.parseInt(capField.getText().trim());
            double mil = Double.parseDouble(mileageField.getText().trim());
            double chg = Double.parseDouble(chargeField.getText().trim());
            double misc = Double.parseDouble(miscField.getText().trim());
            return new Vehicle(0, type, cap, mil, chg, misc);
        } catch (NumberFormatException ex) {
            error("Numeric fields must be valid numbers.");
            return null;
        }
    }

    private void clearForm() {
        typeField.setText("");
        capField.setText("");
        mileageField.setText("");
        chargeField.setText("");
        miscField.setText("");
        table.clearSelection();
    }

    // ---- Style helpers ----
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

    private void styleField(JTextField f) {
        f.setBackground(new Color(40, 65, 110));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 120, 200)),
                new EmptyBorder(3, 6, 3, 6)));
    }

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(200, 220, 255));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return b;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
