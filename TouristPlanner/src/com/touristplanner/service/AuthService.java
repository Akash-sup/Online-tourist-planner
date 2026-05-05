package com.touristplanner.service;

import com.touristplanner.dao.UserDAO;
import com.touristplanner.model.User;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /** Returns authenticated User or null */
    public User login(String username, String password) {
        try {
            return userDAO.login(username.trim(), password.trim());
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean register(String username, String password, String email, String fullName) {
        try {
            if (userDAO.usernameExists(username.trim()))
                return false;
            User u = new User();
            u.setUsername(username.trim());
            u.setPassword(password.trim());
            u.setEmail(email.trim());
            u.setFullName(fullName.trim());
            return userDAO.register(u);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean usernameExists(String username) {
        try {
            return userDAO.usernameExists(username);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
