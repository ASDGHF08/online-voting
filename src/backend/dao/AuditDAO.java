package backend.dao;

import backend.db.DBConnection;
import backend.model.AuditLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * AuditDAO.java
 * -------------
 * Data Access Object for the `audit_log` table.
 * Logs every significant admin action with a timestamp.
 *
 * Action constants (use these when calling log()):
 *   ADD_CANDIDATE, UPDATE_CANDIDATE, DELETE_CANDIDATE
 *   ADD_VOTER, UPDATE_VOTER, DELETE_VOTER
 *   START_ELECTION, END_ELECTION, RESET_ELECTION
 *   CREATE_ELECTION, DELETE_ELECTION
 */
public class AuditDAO {

    // ── Action type constants ─────────────────────────────────────────────────
    public static final String ADD_CANDIDATE    = "ADD_CANDIDATE";
    public static final String UPDATE_CANDIDATE = "UPDATE_CANDIDATE";
    public static final String DELETE_CANDIDATE = "DELETE_CANDIDATE";
    public static final String ADD_VOTER        = "ADD_VOTER";
    public static final String UPDATE_VOTER     = "UPDATE_VOTER";
    public static final String DELETE_VOTER     = "DELETE_VOTER";
    public static final String START_ELECTION   = "START_ELECTION";
    public static final String END_ELECTION     = "END_ELECTION";
    public static final String RESET_ELECTION   = "RESET_ELECTION";
    public static final String CREATE_ELECTION  = "CREATE_ELECTION";
    public static final String DELETE_ELECTION  = "DELETE_ELECTION";

    /**
     * log() — Record an Admin Action
     * ---------------------------------
     * Inserts a new row into the audit_log table with the action type,
     * a human-readable description, and the current timestamp (NOW()).
     *
     * @param adminId      ID of the admin performing the action
     * @param action       one of the action constants above
     * @param description  human-readable detail (e.g. "Added candidate: John Doe")
     */
    public void log(int adminId, String action, String description) {
        String sql = "INSERT INTO audit_log (admin_id, action, description, performed_at) " +
                     "VALUES (?, ?, ?, NOW())";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.setString(2, action);
            ps.setString(3, description);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Audit log failures should never crash the app — just print the error
            System.err.println("[AuditDAO.log] " + e.getMessage());
        }
    }

    /**
     * getAllLogs() — Fetch All Audit Log Entries
     * -------------------------------------------
     * Returns all audit log rows ordered by newest first.
     * Used in the Audit Log panel in the admin dashboard.
     */
    public List<AuditLog> getAllLogs() {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_log ORDER BY performed_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[AuditDAO.getAllLogs] " + e.getMessage());
        }
        return list;
    }

    /**
     * getLogsByAdmin() — Fetch Logs for a Specific Admin
     */
    public List<AuditLog> getLogsByAdmin(int adminId) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_log WHERE admin_id = ? ORDER BY performed_at DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, adminId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[AuditDAO.getLogsByAdmin] " + e.getMessage());
        }
        return list;
    }

    /**
     * clearLogs() — Delete All Audit Logs
     * Called during full election reset.
     */
    public boolean clearLogs() {
        String sql = "DELETE FROM audit_log";
        try (Statement st = DBConnection.getConnection().createStatement()) {
            st.executeUpdate(sql);
            return true;
        } catch (SQLException e) {
            System.err.println("[AuditDAO.clearLogs] " + e.getMessage());
        }
        return false;
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        return new AuditLog(
            rs.getInt("log_id"),
            rs.getInt("admin_id"),
            rs.getString("action"),
            rs.getString("description"),
            rs.getTimestamp("performed_at").toLocalDateTime()
        );
    }
}
