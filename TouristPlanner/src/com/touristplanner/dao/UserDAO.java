package com.touristplanner.dao;

import com.touristplanner.db.DBConnection;
import com.touristplanner.model.User;

import java.sql.*;

public class UserDAO {

    /** Returns user if credentials match, else null */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return map(rs);
        }
        return null;
    }

    /** Register a new END USER */
    public boolean register(User user) throws SQLException {
        String sql = "INSERT INTO users (username,password,role,email,full_name) VALUES (?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, "USER");
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getFullName());
            return ps.executeUpdate() > 0;
        }
    }

    /** Check if username already exists */
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT id FROM users WHERE username=?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeQuery().next();
        }
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                rs.getString("role"), rs.getString("email"), rs.getString("full_name"));
    }
}
