package auth;

import db.DBConnection;
import java.sql.*;

public class AuthService {

    public static int login(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT user_id FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password); // For production: store and compare a hash
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            } else {
                System.out.println("Invalid credentials.");
            }
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return -1;
    }

    public static String getRole(int userId) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT role FROM users WHERE user_id=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("role");
        } catch (Exception e) {
            System.out.println("Role fetch error: " + e.getMessage());
        }
        return null;
    }

    public static void changePassword(int userId, String newPass) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE users SET password=? WHERE user_id=?");
            ps.setString(1, newPass); // hash here in real apps
            ps.setInt(2, userId);
            ps.executeUpdate();
            System.out.println("Password changed successfully!");
        } catch (Exception e) {
            System.out.println("Change password error: " + e.getMessage());
        }
    }
}
