package com.touristplanner.dao;

import com.touristplanner.db.DBConnection;
import com.touristplanner.model.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public boolean create(Booking b) throws SQLException {
        String sql = "INSERT INTO bookings (user_id,schedule_id,num_persons,total_cost,payment_status,credit_card_last4) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getUserId());
            ps.setInt(2, b.getScheduleId());
            ps.setInt(3, b.getNumPersons());
            ps.setDouble(4, b.getTotalCost());
            ps.setString(5, "PAID");
            ps.setString(6, b.getCreditCardLast4());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next())
                    b.setId(keys.getInt(1));
            }
            return rows > 0;
        }
    }

    /** Get all bookings for a specific user */
    public List<Booking> getByUser(int userId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS package_name, u.username, " +
                "s.start_date, s.end_date " +
                "FROM bookings b " +
                "JOIN schedules s ON b.schedule_id = s.id " +
                "JOIN packages  p ON s.package_id  = p.id " +
                "JOIN users     u ON b.user_id      = u.id " +
                "WHERE b.user_id=? ORDER BY b.booked_at DESC";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(map(rs));
        }
        return list;
    }

    /** Get ALL bookings (Admin view) */
    public List<Booking> getAll() throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS package_name, u.username, " +
                "s.start_date, s.end_date " +
                "FROM bookings b " +
                "JOIN schedules s ON b.schedule_id = s.id " +
                "JOIN packages  p ON s.package_id  = p.id " +
                "JOIN users     u ON b.user_id      = u.id " +
                "ORDER BY b.booked_at DESC";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(map(rs));
        }
        return list;
    }

    /** Revenue per package (for reports) */
    public List<Object[]> getRevenueByPackage() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT p.name, COUNT(b.id) AS bookings, SUM(b.num_persons) AS persons, " +
                "SUM(b.total_cost) AS revenue " +
                "FROM bookings b " +
                "JOIN schedules s ON b.schedule_id = s.id " +
                "JOIN packages  p ON s.package_id  = p.id " +
                "GROUP BY p.name ORDER BY revenue DESC";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[] {
                        rs.getString("name"),
                        rs.getInt("bookings"),
                        rs.getInt("persons"),
                        rs.getDouble("revenue")
                });
            }
        }
        return rows;
    }

    /** Vehicle engagement report */
    public List<Object[]> getVehicleEngagement() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT v.vehicle_type, COUNT(s.id) AS trips, " +
                "SUM(DATEDIFF(s.end_date, s.start_date)+1) AS days_engaged " +
                "FROM schedules s " +
                "JOIN vehicles v ON s.vehicle_id = v.id " +
                "WHERE s.status != 'CANCELLED' " +
                "GROUP BY v.vehicle_type ORDER BY trips DESC";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[] {
                        rs.getString("vehicle_type"),
                        rs.getInt("trips"),
                        rs.getInt("days_engaged")
                });
            }
        }
        return rows;
    }

    /** Total revenue summary */
    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_cost),0) FROM bookings WHERE payment_status='PAID'";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            if (rs.next())
                return rs.getDouble(1);
        }
        return 0;
    }

    private Booking map(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setUserId(rs.getInt("user_id"));
        b.setScheduleId(rs.getInt("schedule_id"));
        b.setNumPersons(rs.getInt("num_persons"));
        b.setTotalCost(rs.getDouble("total_cost"));
        b.setPaymentStatus(rs.getString("payment_status"));
        b.setCreditCardLast4(rs.getString("credit_card_last4"));
        b.setBookedAt(rs.getTimestamp("booked_at"));
        b.setPackageName(rs.getString("package_name"));
        b.setUsername(rs.getString("username"));
        b.setStartDate(rs.getString("start_date"));
        b.setEndDate(rs.getString("end_date"));
        return b;
    }
}
