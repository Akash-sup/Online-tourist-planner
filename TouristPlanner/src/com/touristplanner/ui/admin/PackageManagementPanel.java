package com.touristplanner.ui.admin;

import com.touristplanner.model.Package;
import com.touristplanner.model.PackageDestination;
import com.touristplanner.service.PackageService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PackageManagementPanel extends JPanel {

    private final PackageService service = new PackageService();
    private DefaultTableModel pkgModel, destModel;
    private JTable pkgTable, destTable;
    private List<Package> packages;
    private List<PackageDestination> destinations;
    private int selectedPkgId = -1;

    // Package form
    private JTextField nameField, capField, priceField, statusField;
    private JTextArea foodArea, accomArea, sightArea;

    // Destination form
    private JTextField destNameField, daysField;

    public PackageManagementPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(22, 38, 65));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        buildUI();
        loadPackages();
    }

    private void buildUI() {
        // Split: packages on left, destinations on right
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildPackageSection(), buildDestinationSection());
        split.setDividerLocation(580);
        split.setOpaque(false);
        split.setBackground(new Color(22, 38, 65));
        add(split, BorderLayout.CENTER);
    }

    // ---- Package section ----
    private JPanel buildPackageSection() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(new Color(22, 38, 65));

        String[] cols = { "ID", "Name", "Capacity", "Price/Person", "Status" };
        pkgModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        pkgTable = new JTable(pkgModel);
        styleTable(pkgTable);
        pkgTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pkgTable.getSelectionModel().addListSelectionListener(e -> onPackageSelect());
        p.add(new JScrollPane(pkgTable), BorderLayout.CENTER);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(28, 48, 80));
        form.setBorder(titled("Package Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 8, 4, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        nameField = tf();
        capField = tf();
        priceField = tf();
        statusField = tf();
        foodArea = ta();
        accomArea = ta();
        sightArea = ta();

        String[] lbs = { "Name:", "Capacity:", "Price/Person:", "Food Details:", "Accommodation:", "Sightseeing:",
                "Status:" };
        Component[] flds = { nameField, capField, priceField, new JScrollPane(foodArea), new JScrollPane(accomArea),
                new JScrollPane(sightArea), statusField };
        for (int i = 0; i < lbs.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            form.add(fl(lbs[i]), g);
            g.gridx = 1;
            form.add(flds[i], g);
        }
        JPanel btns = new JPanel(new FlowLayout());
        btns.setOpaque(false);
        JButton a = btn("Add", new Color(50, 180, 100)), u = btn("Update", new Color(50, 140, 220)),
                d = btn("Delete", new Color(200, 60, 60)), c = btn("Clear", new Color(100, 100, 100));
        a.addActionListener(e -> addPackage());
        u.addActionListener(e -> updatePackage());
        d.addActionListener(e -> deletePackage());
        c.addActionListener(e -> clearPackageForm());
        btns.add(a);
        btns.add(u);
        btns.add(d);
        btns.add(c);
        g.gridx = 0;
        g.gridy = lbs.length;
        g.gridwidth = 2;
        form.add(btns, g);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    // ---- Destination section ----
    private JPanel buildDestinationSection() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(new Color(22, 38, 65));

        JLabel hint = new JLabel("  Select a package to manage its destinations");
        hint.setForeground(new Color(180, 210, 255));
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        p.add(hint, BorderLayout.NORTH);

        String[] cols = { "ID", "Destination", "Days/Nights" };
        destModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        destTable = new JTable(destModel);
        styleTable(destTable);
        p.add(new JScrollPane(destTable), BorderLayout.CENTER);

        // Destination form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(28, 48, 80));
        form.setBorder(titled("Add Destination"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        destNameField = tf();
        daysField = tf();
        g.gridx = 0;
        g.gridy = 0;
        form.add(fl("Destination:"), g);
        g.gridx = 1;
        form.add(destNameField, g);
        g.gridx = 0;
        g.gridy = 1;
        form.add(fl("Days/Nights:"), g);
        g.gridx = 1;
        form.add(daysField, g);
        JPanel btns = new JPanel(new FlowLayout());
        btns.setOpaque(false);
        JButton add = btn("Add Dest", new Color(50, 180, 100)), del = btn("Remove", new Color(200, 60, 60));
        add.addActionListener(e -> addDestination());
        del.addActionListener(e -> removeDestination());
        btns.add(add);
        btns.add(del);
        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 2;
        form.add(btns, g);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    // ---- Data ops ----
    private void loadPackages() {
        pkgModel.setRowCount(0);
        packages = service.getAllPackages();
        for (Package pk : packages)
            pkgModel.addRow(new Object[] { pk.getId(), pk.getName(), pk.getCapacity(), pk.getPricePerPerson(),
                    pk.getStatus() });
    }

    private void onPackageSelect() {
        int row = pkgTable.getSelectedRow();
        if (row < 0 || row >= packages.size())
            return;
        Package pk = packages.get(row);
        selectedPkgId = pk.getId();
        nameField.setText(pk.getName());
        capField.setText(String.valueOf(pk.getCapacity()));
        priceField.setText(String.valueOf(pk.getPricePerPerson()));
        statusField.setText(pk.getStatus());
        foodArea.setText(pk.getFoodDetails());
        accomArea.setText(pk.getAccommodation());
        sightArea.setText(pk.getSightseeing());
        loadDestinations(pk.getId());
    }

    private void loadDestinations(int pkgId) {
        destModel.setRowCount(0);
        destinations = service.getDestinations(pkgId);
        for (PackageDestination d : destinations)
            destModel.addRow(new Object[] { d.getId(), d.getDestinationName(), d.getNoOfDaysNights() });
    }

    private void addPackage() {
        Package pk = buildPkg();
        if (pk == null)
            return;
        if (service.addPackage(pk)) {
            loadPackages();
            clearPackageForm();
            info("Package added!");
        } else
            error("Failed to add package.");
    }

    private void updatePackage() {
        if (selectedPkgId < 0) {
            error("Select a package.");
            return;
        }
        Package pk = buildPkg();
        if (pk == null)
            return;
        pk.setId(selectedPkgId);
        if (service.updatePackage(pk)) {
            loadPackages();
            info("Package updated!");
        } else
            error("Failed to update.");
    }

    private void deletePackage() {
        if (selectedPkgId < 0) {
            error("Select a package.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete package and all its destinations?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        if (service.deletePackage(selectedPkgId)) {
            clearPackageForm();
            loadPackages();
            destModel.setRowCount(0);
            info("Deleted.");
        } else
            error("Cannot delete — package may have bookings.");
    }

    private void addDestination() {
        if (selectedPkgId < 0) {
            error("Select a package first.");
            return;
        }
        String name = destNameField.getText().trim(), days = daysField.getText().trim();
        if (name.isEmpty()) {
            error("Destination name required.");
            return;
        }
        PackageDestination d = new PackageDestination(0, selectedPkgId, name, days);
        if (service.addDestination(d)) {
            loadDestinations(selectedPkgId);
            destNameField.setText("");
            daysField.setText("");
        } else
            error("Failed to add destination.");
    }

    private void removeDestination() {
        int row = destTable.getSelectedRow();
        if (row < 0) {
            error("Select a destination.");
            return;
        }
        int id = destinations.get(row).getId();
        if (service.deleteDestination(id))
            loadDestinations(selectedPkgId);
        else
            error("Failed to remove destination.");
    }

    private Package buildPkg() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                error("Name required.");
                return null;
            }
            int cap = Integer.parseInt(capField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            String status = statusField.getText().trim().isEmpty() ? "ACTIVE" : statusField.getText().trim();
            return new Package(0, name, cap, foodArea.getText().trim(), accomArea.getText().trim(),
                    sightArea.getText().trim(), price, status);
        } catch (NumberFormatException e) {
            error("Numeric fields must be valid.");
            return null;
        }
    }

    private void clearPackageForm() {
        selectedPkgId = -1;
        nameField.setText("");
        capField.setText("");
        priceField.setText("");
        statusField.setText("ACTIVE");
        foodArea.setText("");
        accomArea.setText("");
        sightArea.setText("");
        pkgTable.clearSelection();
        destModel.setRowCount(0);
    }

    // ---- Helpers ----
    private JTextField tf() {
        JTextField f = new JTextField(16);
        styleField(f);
        return f;
    }

    private JTextArea ta() {
        JTextArea a = new JTextArea(2, 16);
        a.setBackground(new Color(40, 65, 110));
        a.setForeground(Color.WHITE);
        a.setCaretColor(Color.WHITE);
        a.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(3, 6, 3, 6));
        return a;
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

    private void styleField(JTextField f) {
        f.setBackground(new Color(40, 65, 110));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(80, 120, 200)),
                new EmptyBorder(3, 6, 3, 6)));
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

    private javax.swing.border.Border titled(String t) {
        return BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(80, 120, 200)), t, 0, 0,
                new Font("Segoe UI", Font.BOLD, 12), new Color(200, 220, 255));
    }

    private void info(String m) {
        JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String m) {
        JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
