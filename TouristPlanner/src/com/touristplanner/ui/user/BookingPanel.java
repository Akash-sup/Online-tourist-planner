package com.touristplanner.ui.user;

import com.touristplanner.model.Package;
import com.touristplanner.model.Schedule;
import com.touristplanner.service.BookingService;
import com.touristplanner.service.PackageService;
import com.touristplanner.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class BookingPanel extends JPanel {

    private final BookingService bookingService = new BookingService();
    private final PackageService packageService = new PackageService();
    private final User user;

    private JComboBox<Schedule> scheduleCombo;
    private JTextField personsField, cardField;
    private JLabel costLabel, pkgInfoLabel;
    private List<Schedule> schedules;

    public BookingPanel(User user) {
        this.user = user;
        setLayout(new GridBagLayout());
        setBackground(new Color(22, 38, 65));
        setBorder(new EmptyBorder(20, 40, 20, 40));
        buildUI();
        loadSchedules();
    }

    private void buildUI() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        // Heading
        JLabel heading = new JLabel("Book a Tour Package", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(new Color(255, 204, 0));
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        add(heading, g);

        // Package info (lazy loaded from schedule selection)
        pkgInfoLabel = new JLabel(" ", SwingConstants.CENTER);
        pkgInfoLabel.setForeground(new Color(180, 220, 255));
        pkgInfoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        g.gridy = 1;
        add(pkgInfoLabel, g);

        // Schedule dropdown
        g.gridwidth = 1;
        g.gridx = 0;
        g.gridy = 2;
        add(fl("Available Schedule:"), g);
        scheduleCombo = new JComboBox<>();
        styleCombo(scheduleCombo);
        scheduleCombo.addActionListener(e -> updateCost());
        g.gridx = 1;
        add(scheduleCombo, g);

        // Number of persons
        g.gridx = 0;
        g.gridy = 3;
        add(fl("Number of Persons:"), g);
        personsField = tf();
        g.gridx = 1;
        add(personsField, g);
        personsField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateCost();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateCost();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateCost();
            }
        });

        // Credit card
        g.gridx = 0;
        g.gridy = 4;
        add(fl("Credit Card Number:"), g);
        cardField = tf();
        g.gridx = 1;
        add(cardField, g);

        // Cost display
        g.gridx = 0;
        g.gridy = 5;
        add(fl("Estimated Total:"), g);
        costLabel = new JLabel("₹ 0.00");
        costLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        costLabel.setForeground(new Color(100, 240, 140));
        g.gridx = 1;
        add(costLabel, g);

        // Book button
        JButton bookBtn = new JButton("  Confirm Booking & Pay  ");
        bookBtn.setBackground(new Color(255, 160, 0));
        bookBtn.setForeground(new Color(18, 32, 55));
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        bookBtn.setFocusPainted(false);
        bookBtn.setBorderPainted(false);
        bookBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bookBtn.addActionListener(e -> book());
        g.gridx = 0;
        g.gridy = 6;
        g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER;
        g.fill = GridBagConstraints.NONE;
        add(bookBtn, g);
    }

    private void loadSchedules() {
        scheduleCombo.removeAllItems();
        schedules = packageService.getAvailableSchedules();
        if (schedules.isEmpty()) {
            scheduleCombo.addItem(null);
            pkgInfoLabel.setText("No schedules available at this time.");
        } else {
            for (Schedule s : schedules)
                scheduleCombo.addItem(s);
        }
        updateCost();
    }

    private void updateCost() {
        Schedule s = (Schedule) scheduleCombo.getSelectedItem();
        if (s == null) {
            costLabel.setText("₹ 0.00");
            pkgInfoLabel.setText("");
            return;
        }

        Package pkg = packageService.getPackageWithDestinations(s.getPackageId());
        if (pkg != null) {
            pkgInfoLabel.setText(
                    String.format("<html><center>%s &nbsp;|&nbsp; %s → %s &nbsp;|&nbsp; ₹%.2f/person</center></html>",
                            pkg.getName(), s.getStartDate(), s.getEndDate(), pkg.getPricePerPerson()));
            try {
                int persons = Integer.parseInt(personsField.getText().trim());
                costLabel.setText(String.format("₹ %.2f", persons * pkg.getPricePerPerson()));
            } catch (NumberFormatException ex) {
                costLabel.setText("₹ 0.00");
            }
        }
    }

    private void book() {
        Schedule s = (Schedule) scheduleCombo.getSelectedItem();
        if (s == null) {
            error("No schedule selected.");
            return;
        }

        Package pkg = packageService.getPackageWithDestinations(s.getPackageId());
        if (pkg == null) {
            error("Package details unavailable.");
            return;
        }

        String personsStr = personsField.getText().trim();
        String card = cardField.getText().trim();

        int persons;
        try {
            persons = Integer.parseInt(personsStr);
        } catch (NumberFormatException e) {
            error("Enter a valid number of persons.");
            return;
        }

        if (persons > pkg.getCapacity()) {
            error("Number of persons exceeds package capacity of " + pkg.getCapacity());
            return;
        }

        String result = bookingService.bookWithCost(user.getId(), s.getId(),
                persons, pkg.getPricePerPerson(), card);

        if (result == null) {
            double total = persons * pkg.getPricePerPerson();
            JOptionPane.showMessageDialog(this,
                    String.format("<html><b>Booking Confirmed!</b><br><br>" +
                            "Package: <b>%s</b><br>" +
                            "Travel: <b>%s → %s</b><br>" +
                            "Persons: <b>%d</b><br>" +
                            "Total Paid: <b>₹%.2f</b><br>" +
                            "Card ending in: <b>****%s</b><br><br>" +
                            "Thank you for booking with Tourist Planner!</html>",
                            pkg.getName(), s.getStartDate(), s.getEndDate(),
                            persons, total,
                            card.replaceAll("\\s", "").substring(Math.max(0, card.replaceAll("\\s", "").length() - 4))),
                    "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
            personsField.setText("");
            cardField.setText("");
            updateCost();
        } else {
            error(result);
        }
    }

    private JTextField tf() {
        JTextField f = new JTextField(18);
        f.setBackground(new Color(40, 65, 110));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 120, 200)), new EmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JLabel fl(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(new Color(200, 220, 255));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return l;
    }

    @SuppressWarnings("unchecked")
    private void styleCombo(JComboBox c) {
        c.setBackground(new Color(40, 65, 110));
        c.setForeground(Color.WHITE);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void error(String m) {
        JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
