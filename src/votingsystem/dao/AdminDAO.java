package votingsystem.dao;

import votingsystem.db.DBConnection;
import votingsystem.model.Admin;

import java.sql.*;

/**
 * Data-access operations for the `admin` table.
 */
public class AdminDAO {

    /**
     * Verifies admin credentials.
     *
     * @return the matching Admin object, or null if credentials are wrong.
     */
    public Admin login(String username, String password) {
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[AdminDAO.login] " + e.getMessage());
        }
        return null;
    }

    /**
     * Changes the admin password.
     *
     * @return true on success.
     */
    public boolean updatePassword(int adminId, String newPassword) {
        String sql = "UPDATE admin SET password = ? WHERE admin_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, adminId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AdminDAO.updatePassword] " + e.getMessage());
        }
        return false;
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Admin mapRow(ResultSet rs) throws SQLException {
        return new Admin(
            rs.getInt("admin_id"),
            rs.getString("username"),
            rs.getString("password")
        );
    }
}
