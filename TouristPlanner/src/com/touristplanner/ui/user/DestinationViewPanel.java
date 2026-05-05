package com.touristplanner.ui.user;

import com.touristplanner.model.Package;
import com.touristplanner.model.PackageDestination;
import com.touristplanner.service.PackageService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DestinationViewPanel extends JPanel {

    private final PackageService service = new PackageService();
    private DefaultTableModel pkgModel, destModel;
    private JTable pkgTable;
    private List<Package> packages;

    public DestinationViewPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(22, 38, 65));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        buildUI();
        loadPackages();
    }

    private void buildUI() {
        JLabel heading = new JLabel("Available Tour Packages & Destinations", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(new Color(255, 204, 0));
        heading.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(heading, BorderLayout.NORTH);

        // Package table
        String[] pkgCols = { "ID", "Package Name", "Capacity", "Price/Person (₹)", "Food", "Accommodation",
                "Sightseeing", "Status" };
        pkgModel = new DefaultTableModel(pkgCols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        pkgTable = new JTable(pkgModel);
        styleTable(pkgTable);
        pkgTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pkgTable.getSelectionModel().addListSelectionListener(e -> showDestinations());

        // Destination detail area
        String[] destCols = { "Destination", "Days / Nights" };
        destModel = new DefaultTableModel(destCols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable destTable = new JTable(destModel);
        styleTable(destTable);
        destTable.setPreferredScrollableViewportSize(new Dimension(0, 120));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(pkgTable), new JScrollPane(destTable));
        split.setDividerLocation(320);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        JButton refresh = new JButton("🔄 Refresh");
        refresh.setBackground(new Color(50, 140, 220));
        refresh.setForeground(Color.WHITE);
        refresh.setFocusPainted(false);
        refresh.setBorderPainted(false);
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refresh.addActionListener(e -> loadPackages());
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bot.setOpaque(false);
        bot.add(refresh);
        add(bot, BorderLayout.SOUTH);
    }

    private void loadPackages() {
        pkgModel.setRowCount(0);
        packages = service.getAllPackages();
        for (Package p : packages) {
            pkgModel.addRow(new Object[] { p.getId(), p.getName(), p.getCapacity(),
                    String.format("₹%.2f", p.getPricePerPerson()),
                    p.getFoodDetails(), p.getAccommodation(), p.getSightseeing(), p.getStatus() });
        }
        destModel.setRowCount(0);
    }

    private void showDestinations() {
        int row = pkgTable.getSelectedRow();
        if (row < 0 || row >= packages.size())
            return;
        destModel.setRowCount(0);
        List<PackageDestination> dests = service.getDestinations(packages.get(row).getId());
        for (PackageDestination d : dests)
            destModel.addRow(new Object[] { d.getDestinationName(), d.getNoOfDaysNights() });
    }

    private void styleTable(JTable t) {
        t.setBackground(new Color(28, 48, 80));
        t.setForeground(Color.WHITE);
        t.setGridColor(new Color(60, 90, 140));
        t.setRowHeight(26);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setBackground(new Color(18, 32, 55));
        t.getTableHeader().setForeground(new Color(255, 204, 0));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    }
}
