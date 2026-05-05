package com.touristplanner.dao;

import com.touristplanner.db.DBConnection;
import com.touristplanner.model.Schedule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAO {

    /**
     * Returns true if the given vehicle is FREE in the requested date range.
     * A vehicle is busy if any existing schedule's [start,end] overlaps with
     * [start,end].
     * (Overlap: existing.start <= newEnd AND existing.end >= newStart)
     * Excludes a specific schedule id when editing (pass 0 to skip).
     */
    public boolean isVehicleAvailable(int vehicleId, Date start, Date end, int excludeScheduleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM schedules " +
                "WHERE vehicle_id=? AND status != 'CANCELLED' " +
                "AND start_date <= ? AND end_date >= ? " +
                (excludeScheduleId > 0 ? "AND id != ?" : "");
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setDate(2, end);
            ps.setDate(3, start);
            if (excludeScheduleId > 0)
                ps.setInt(4, excludeScheduleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt(1) == 0;
        }
        return false;
    }

    public boolean add(Schedule s) throws SQLException {
        String sql = "INSERT INTO schedules (package_id,vehicle_id,start_date,end_date,status) VALUES (?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getPackageId());
            ps.setInt(2, s.getVehicleId());
            ps.setDate(3, s.getStartDate());
            ps.setDate(4, s.getEndDate());
            ps.setString(5, s.getStatus() == null ? "SCHEDULED" : s.getStatus());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next())
                    s.setId(keys.getInt(1));
            }
            return rows > 0;
        }
    }

    public List<Schedule> getAll() throws SQLException {
        List<Schedule> list = new ArrayList<>();
        String sql = "SELECT s.*, p.name AS package_name, v.vehicle_type " +
                "FROM schedules s " +
                "JOIN packages p ON s.package_id = p.id " +
                "JOIN vehicles v ON s.vehicle_id  = v.id " +
                "ORDER BY s.start_date";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(map(rs));
        }
        return list;
    }

    public List<Schedule> getAvailableForBooking() throws SQLException {
        List<Schedule> list = new ArrayList<>();
        String sql = "SELECT s.*, p.name AS package_name, v.vehicle_type " +
                "FROM schedules s " +
                "JOIN packages p ON s.package_id = p.id " +
                "JOIN vehicles v ON s.vehicle_id  = v.id " +
                "WHERE s.status='SCHEDULED' AND s.start_date >= CURDATE() " +
                "ORDER BY s.start_date";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(map(rs));
        }
        return list;
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE schedules SET status=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Schedule map(ResultSet rs) throws SQLException {
        Schedule s = new Schedule();
        s.setId(rs.getInt("id"));
        s.setPackageId(rs.getInt("package_id"));
        s.setVehicleId(rs.getInt("vehicle_id"));
        s.setStartDate(rs.getDate("start_date"));
        s.setEndDate(rs.getDate("end_date"));
        s.setStatus(rs.getString("status"));
        s.setPackageName(rs.getString("package_name"));
        s.setVehicleType(rs.getString("vehicle_type"));
        return s;
    }
}
