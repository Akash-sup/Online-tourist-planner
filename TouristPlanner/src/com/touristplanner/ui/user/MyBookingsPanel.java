package com.touristplanner.ui.user;

import com.touristplanner.model.Booking;
import com.touristplanner.model.User;
import com.touristplanner.service.BookingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyBookingsPanel extends JPanel {

    private final BookingService service = new BookingService();
    private final User user;
    private DefaultTableModel tableModel;

    public MyBookingsPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(22, 38, 65));
        setBorder(new EmptyBorder(14, 14, 14, 14));
        buildUI();
        loadBookings();
    }

    private void buildUI() {
        JLabel heading = new JLabel("My Bookings", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(new Color(255, 204, 0));
        heading.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(heading, BorderLayout.NORTH);

        String[] cols = { "Booking ID", "Package", "Travel Dates", "Persons", "Total Paid (₹)", "Card", "Booked On" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setBackground(new Color(28, 48, 80));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(60, 90, 140));
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setBackground(new Color(18, 32, 55));
        table.getTableHeader().setForeground(new Color(255, 204, 0));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = new JButton("🔄 Refresh");
        refresh.setBackground(new Color(50, 140, 220));
        refresh.setForeground(Color.WHITE);
        refresh.setFocusPainted(false);
        refresh.setBorderPainted(false);
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refresh.addActionListener(e -> loadBookings());
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bot.setOpaque(false);
        bot.add(refresh);
        add(bot, BorderLayout.SOUTH);
    }

    private void loadBookings() {
        tableModel.setRowCount(0);
        List<Booking> bookings = service.getMyBookings(user.getId());
        if (bookings.isEmpty()) {
            tableModel.addRow(new Object[] { "—", "No bookings yet", "", "", "", "", "" });
            return;
        }
        for (Booking b : bookings) {
            tableModel.addRow(new Object[] {
                    b.getId(), b.getPackageName(),
                    b.getStartDate() + " → " + b.getEndDate(),
                    b.getNumPersons(), String.format("₹%.2f", b.getTotalCost()),
                    "****" + b.getCreditCardLast4(),
                    b.getBookedAt() != null ? b.getBookedAt().toString().substring(0, 16) : ""
            });
        }
    }
}
