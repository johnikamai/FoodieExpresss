package controllers;

import database.DatabaseConnection;
import models.User;

import java.sql.*;

public class UserController {
    private final Connection conn;

    public UserController() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public boolean registerUser(String name, String email, String password, String phone) {
        if (emailExists(email)) return false;
        String sql = "INSERT INTO users (name, email, password, phone) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim()); ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, password); ps.setString(4, phone.trim());
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println("registerUser: " + e.getMessage()); return false; }
    }

    private boolean emailExists(String email) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE email = ?")) {
            ps.setString(1, email.trim().toLowerCase());
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    public User loginUser(String email, String password) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE email = ? AND password = ?")) {
            ps.setString(1, email.trim().toLowerCase()); ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        } catch (SQLException e) { System.err.println("loginUser: " + e.getMessage()); }
        return null;
    }

    public boolean loginAdmin(String email, String password) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM admin WHERE email = ? AND password = ?")) {
            ps.setString(1, email.trim().toLowerCase()); ps.setString(2, password);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    public boolean updateProfile(int userId, String name, String phone, String newPassword) {
        String sql = newPassword != null && !newPassword.isEmpty()
            ? "UPDATE users SET name=?, phone=?, password=? WHERE id=?"
            : "UPDATE users SET name=?, phone=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim()); ps.setString(2, phone.trim());
            if (newPassword != null && !newPassword.isEmpty()) {
                ps.setString(3, newPassword); ps.setInt(4, userId);
            } else { ps.setInt(3, userId); }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("updateProfile: " + e.getMessage()); return false; }
    }

    public User getUserById(int id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        } catch (SQLException e) { System.err.println("getUserById: " + e.getMessage()); }
        return null;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("name"),
            rs.getString("email"), rs.getString("password"), rs.getString("phone"));
    }
}
