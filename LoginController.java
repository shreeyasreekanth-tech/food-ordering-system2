package controller;

import database.DBConnection;
import model.User;
import utils.ValidationUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {
    public User login(String username, String password, String role) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public String register(User user, String confirmPassword) throws SQLException {
        if (ValidationUtils.isBlank(user.getFullName()) || ValidationUtils.isBlank(user.getEmail())
                || ValidationUtils.isBlank(user.getPhone()) || ValidationUtils.isBlank(user.getUsername())
                || ValidationUtils.isBlank(user.getPassword()) || ValidationUtils.isBlank(confirmPassword)) {
            return "All fields are required.";
        }
        if (!ValidationUtils.isValidEmail(user.getEmail())) {
            return "Please enter a valid email address.";
        }
        if (!user.getPassword().equals(confirmPassword)) {
            return "Password and confirm password do not match.";
        }

        String sql = "INSERT INTO users (full_name, email, phone, username, password, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getUsername());
            ps.setString(5, user.getPassword());
            ps.setString(6, "Customer");
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("duplicate")) {
                return "Username or email already exists.";
            }
            throw ex;
        }
    }

    public java.util.List<User> getCustomers() throws SQLException {
        java.util.List<User> customers = new java.util.ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'Customer' ORDER BY full_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(mapUser(rs));
            }
        }
        return customers;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role"));
    }
}
