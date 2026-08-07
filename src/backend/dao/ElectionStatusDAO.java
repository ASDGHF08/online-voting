package backend.dao;

import backend.db.DBConnection;

import java.sql.*;

/**
 * ElectionStatusDAO.java
 * -----------------------
 * Data Access Object for the `election_status` table.
 *
 * The `election_status` table has only ONE row (id = 1).
 * It acts as a system-wide switch that controls whether voting is open or closed.
 *
 * Three possible status values:
 *   "NOT_STARTED" — Election has not begun yet. Voters cannot log in.
 *   "ONGOING"     — Election is active. Voters can log in and cast votes.
 *   "ENDED"       — Election is closed. No more votes accepted. Results visible.
 *
 * The Admin controls the status via the dashboard sidebar buttons:
 *   ▶ Start Election  → sets status to ONGOING
 *   ■ End Election    → sets status to ENDED
 *   ↺ Reset Election  → sets status to NOT_STARTED
 *
 * VoterLoginFrame checks the status before allowing any voter to log in.
 */
public class ElectionStatusDAO {

    // ── Status constants — use these instead of raw strings everywhere ────────
    public static final String NOT_STARTED = "NOT_STARTED"; // election not yet open
    public static final String ONGOING     = "ONGOING";     // voting is currently open
    public static final String ENDED       = "ENDED";       // voting has closed

    /**
     * getStatus() — Read Current Election Status
     * --------------------------------------------
     * Reads the `status` column from the single row in `election_status` table.
     * Called by:
     *   - VoterLoginFrame: to check if election is ONGOING before allowing login
     *   - AdminDashboardFrame: to display current status in the top bar
     *   - ResultsPanel: to show status label on the results screen
     *
     * Returns NOT_STARTED as a safe default if the query fails.
     *
     * @return  the current election status string ("NOT_STARTED", "ONGOING", or "ENDED")
     */
    public String getStatus() {

        // Query the single control row (id = 1)
        String sql = "SELECT status FROM election_status WHERE id = 1";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getString("status"); // return the status value

        } catch (SQLException e) {
            System.err.println("[ElectionStatusDAO.getStatus] " + e.getMessage());
        }

        // Default to NOT_STARTED if anything goes wrong
        return NOT_STARTED;
    }

    /**
     * setStatus() — Update Election Status
     * ---------------------------------------
     * Updates the `status` column in the single `election_status` row.
     * Called by AdminDashboardFrame when admin clicks:
     *   - "Start Election" → setStatus("ONGOING")
     *   - "End Election"   → setStatus("ENDED")
     *   - "Reset Election" → setStatus("NOT_STARTED")
     *
     * @param status  the new status value to set (use the constants above)
     * @return        true if update succeeded (1 row affected), false otherwise
     */
    public boolean setStatus(String status) {

        // UPDATE the single row identified by id = 1
        String sql = "UPDATE election_status SET status = ? WHERE id = 1";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {

            ps.setString(1, status); // bind the new status value
            return ps.executeUpdate() > 0; // true = row was updated

        } catch (SQLException e) {
            System.err.println("[ElectionStatusDAO.setStatus] " + e.getMessage());
        }

        return false;
    }

    /**
     * isOngoing() — Check if Election is Currently Active
     * -----------------------------------------------------
     * Convenience method that returns true only when status = "ONGOING".
     * Used by AdminDashboardFrame to prevent starting an already-running election.
     *
     * @return  true if election is currently ONGOING
     */
    public boolean isOngoing() {
        return ONGOING.equals(getStatus());
    }

    /**
     * isEnded() — Check if Election Has Ended
     * -----------------------------------------
     * Convenience method that returns true only when status = "ENDED".
     * Can be used to show/hide results or restrict actions after election ends.
     *
     * @return  true if election has ENDED
     */
    public boolean isEnded() {
        return ENDED.equals(getStatus());
    }

    /**
     * isNotStarted() — Check if Election Has Not Started Yet
     * --------------------------------------------------------
     * Convenience method that returns true only when status = "NOT_STARTED".
     * Used to check if it is safe to start a new election.
     *
     * @return  true if election has NOT_STARTED yet
     */
    public boolean isNotStarted() {
        return NOT_STARTED.equals(getStatus());
    }
}
