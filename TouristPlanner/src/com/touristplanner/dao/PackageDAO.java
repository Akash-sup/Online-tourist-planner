package com.touristplanner.dao;

import com.touristplanner.db.DBConnection;
import com.touristplanner.model.Package;
import com.touristplanner.model.PackageDestination;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PackageDAO {

    public List<Package> getAll() throws SQLException {
        List<Package> list = new ArrayList<>();
        String sql = "SELECT * FROM packages ORDER BY id";
        try (Connection c = DBConnection.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(mapPackage(rs));
        }
        return list;
    }

    /** Load a package with its destinations eagerly */
    public Package getWithDestinations(int packageId) throws SQLException {
        Package pkg = null;
        String sql = "SELECT * FROM packages WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, packageId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                pkg = mapPackage(rs);
        }
        if (pkg != null) {
            pkg.setDestinations(getDestinations(packageId));
        }
        return pkg;
    }

    public boolean add(Package pkg) throws SQLException {
        String sql = "INSERT INTO packages (name,capacity,food_details,accommodation,sightseeing,price_per_person,status) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setPackageParams(ps, pkg);
            ps.setString(7, pkg.getStatus() == null ? "ACTIVE" : pkg.getStatus());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next())
                    pkg.setId(keys.getInt(1));
            }
            return rows > 0;
        }
    }

    public boolean update(Package pkg) throws SQLException {
        String sql = "UPDATE packages SET name=?,capacity=?,food_details=?,accommodation=?,sightseeing=?,price_per_person=?,status=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            setPackageParams(ps, pkg);
            ps.setString(7, pkg.getStatus());
            ps.setInt(8, pkg.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM packages WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ---- Destinations ----

    public List<PackageDestination> getDestinations(int packageId) throws SQLException {
        List<PackageDestination> list = new ArrayList<>();
        String sql = "SELECT * FROM package_destinations WHERE package_id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, packageId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapDest(rs));
        }
        return list;
    }

    public boolean addDestination(PackageDestination dest) throws SQLException {
        String sql = "INSERT INTO package_destinations (package_id,destination_name,no_of_days_nights) VALUES (?,?,?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, dest.getPackageId());
            ps.setString(2, dest.getDestinationName());
            ps.setString(3, dest.getNoOfDaysNights());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteDestination(int destId) throws SQLException {
        String sql = "DELETE FROM package_destinations WHERE id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, destId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteAllDestinations(int packageId) throws SQLException {
        String sql = "DELETE FROM package_destinations WHERE package_id=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, packageId);
            return ps.executeUpdate() >= 0;
        }
    }

    // ---- Helpers ----

    private void setPackageParams(PreparedStatement ps, Package pkg) throws SQLException {
        ps.setString(1, pkg.getName());
        ps.setInt(2, pkg.getCapacity());
        ps.setString(3, pkg.getFoodDetails());
        ps.setString(4, pkg.getAccommodation());
        ps.setString(5, pkg.getSightseeing());
        ps.setDouble(6, pkg.getPricePerPerson());
    }

    private Package mapPackage(ResultSet rs) throws SQLException {
        return new Package(
                rs.getInt("id"), rs.getString("name"), rs.getInt("capacity"),
                rs.getString("food_details"), rs.getString("accommodation"),
                rs.getString("sightseeing"), rs.getDouble("price_per_person"), rs.getString("status"));
    }

    private PackageDestination mapDest(ResultSet rs) throws SQLException {
        return new PackageDestination(
                rs.getInt("id"), rs.getInt("package_id"),
                rs.getString("destination_name"), rs.getString("no_of_days_nights"));
    }
}
