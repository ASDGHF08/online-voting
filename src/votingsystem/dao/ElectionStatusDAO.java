package votingsystem.dao;

import votingsystem.db.DBConnection;

import java.sql.*;

/**
 * Manages the single-row `election_status` table.
 * Valid status values: "NOT_STARTED", "ONGOING", "ENDED"
 */
public class ElectionStatusDAO {

    public static final String NOT_STARTED = "NOT_STARTED";
    public static final String ONGOING     = "ONGOING";
    public static final String ENDED       = "ENDED";

    /** Returns the current election status string. */
    public String getStatus() {
        String sql = "SELECT status FROM election_status WHERE id = 1";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getString("status");
        } catch (SQLException e) {
            System.err.println("[ElectionStatusDAO.getStatus] " + e.getMessage());
        }
        return NOT_STARTED;
    }

    /** Updates the election status to the given value. */
    public boolean setStatus(String status) {
        String sql = "UPDATE election_status SET status = ? WHERE id = 1";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElectionStatusDAO.setStatus] " + e.getMessage());
        }
        return false;
    }

    public boolean isOngoing()    { return ONGOING.equals(getStatus());     }
    public boolean isEnded()      { return ENDED.equals(getStatus());       }
    public boolean isNotStarted() { return NOT_STARTED.equals(getStatus()); }
}
