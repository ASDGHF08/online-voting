package backend.dao;

import backend.db.DBConnection;
import backend.model.Admin;

import java.sql.*;

/**
 * AdminDAO.java
 * -------------
 * Data Access Object for the `admin` table.
 * Handles admin login authentication and password updates.
 * All database operations use PreparedStatements to prevent SQL injection.
 */
public class AdminDAO {

    /**
     * login() — Admin Authentication
     * --------------------------------
     * Checks the `admin` table for a matching username and password.
     * Uses a PreparedStatement with two parameters (username, password).
     * If a match is found, maps the ResultSet row to an Admin object and returns it.
     * If no match is found (wrong credentials), returns null.
     * The calling UI (AdminLoginFrame) shows an error if null is returned.
     *
     * @param username  the admin username entered in the login form
     * @param password  the admin password entered in the login form
     * @return          matching Admin object, or null if credentials are invalid
     */
    public Admin login(String username, String password) {

        // SQL query: find admin row where both username AND password match
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {

            // Bind the username and password values to the query placeholders
            ps.setString(1, username);
            ps.setString(2, password);

            // Execute the query and check if a matching row was found
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Row found — map it to an Admin object and return
                    return mapRow(rs);
                }
            }

        } catch (SQLException e) {
            // Log any database error to the console
            System.err.println("[AdminDAO.login] " + e.getMessage());
        }

        // No match found — return null (login failed)
        return null;
    }

    /**
     * updatePassword() — Change Admin Password
     * ------------------------------------------
     * Updates the password for a specific admin identified by admin_id.
     * Used when the admin wants to change their login password.
     * Returns true if the update was successful (1 row affected), false otherwise.
     *
     * @param adminId      the ID of the admin whose password is being changed
     * @param newPassword  the new password to store
     * @return             true if update succeeded, false on failure
     */
    public boolean updatePassword(int adminId, String newPassword) {

        // SQL query: update password for the given admin_id
        String sql = "UPDATE admin SET password = ? WHERE admin_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {

            // Bind the new password and admin ID to the query
            ps.setString(1, newPassword);
            ps.setInt(2, adminId);

            // executeUpdate() returns number of rows affected
            // If > 0, the update was successful
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[AdminDAO.updatePassword] " + e.getMessage());
        }

        return false;
    }

    /**
     * mapRow() — ResultSet to Admin Object
     * --------------------------------------
     * Private helper method that converts a single ResultSet row
     * into an Admin model object.
     * Called internally after a successful database query.
     *
     * @param rs  the ResultSet positioned at the current row
     * @return    an Admin object populated with database values
     */
    private Admin mapRow(ResultSet rs) throws SQLException {
        return new Admin(
            rs.getInt("admin_id"),       // read admin_id column
            rs.getString("username"),    // read username column
            rs.getString("password")     // read password column
        );
    }
}
