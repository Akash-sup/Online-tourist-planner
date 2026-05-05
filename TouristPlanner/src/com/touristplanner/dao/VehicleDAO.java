package com.touristplanner.dao;

import com.touristplanner.db.DBConnection;
import com.touristplanner.model.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public List<Vehicle> getAll() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY id";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(map(rs));
        }
        return list;
    }

    public boolean add(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicles (vehicle_type,capacity,mileage,charge_per_km,misc_charges) VALUES (?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getVehicleType());
            ps.setInt(2, v.getCapacity());
            ps.setDouble(3, v.getMileage());
            ps.setDouble(4, v.getChargePerKm());
            ps.setDouble(5, v.getMiscCharges());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicles SET vehicle_type=?,capacity=?,mileage=?,charge_per_km=?,misc_charges=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getVehicleType());
            ps.setInt(2, v.getCapacity());
            ps.setDouble(3, v.getMileage());
            ps.setDouble(4, v.getChargePerKm());
            ps.setDouble(5, v.getMiscCharges());
            ps.setInt(6, v.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM vehicles WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Vehicle getById(int id) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return map(rs);
        }
        return null;
    }

    private Vehicle map(ResultSet rs) throws SQLException {
        return new Vehicle(
                rs.getInt("id"), rs.getString("vehicle_type"), rs.getInt("capacity"),
                rs.getDouble("mileage"), rs.getDouble("charge_per_km"), rs.getDouble("misc_charges"));
    }
}
