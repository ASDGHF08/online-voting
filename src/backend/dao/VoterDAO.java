package backend.dao;

import backend.db.DBConnection;
import backend.model.Voter;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * VoterDAO.java
 * -------------
 * Data Access Object for the `voters` table.
 * Handles all CRUD operations for voters:
 *   - Login authentication
 *   - Register (add) new voter
 *   - Update voter details
 *   - Delete voter
 *   - Fetch all voters
 *   - Mark voter as voted
 *   - Reset all voter votes (for election reset)
 */
public class VoterDAO {

    /**
     * login() — Voter Authentication
     * --------------------------------
     * Checks the `voters` table for a matching username and password.
     * Called by VoterLoginFrame when a voter tries to log in.
     * Returns the Voter object if credentials match, null otherwise.
     * The calling frame also checks if the election is ONGOING and
     * if the voter has already voted before allowing access.
     *
     * @param username  voter's username entered in the login form
     * @param password  voter's password entered in the login form
     * @return          matching Voter object, or null if login fails
     */
    public Voter login(String username, String password) {

        // SQL: find voter with matching username and password
        String sql = "SELECT * FROM voters WHERE username = ? AND password = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs); // credentials matched
            }

        } catch (SQLException e) {
            System.err.println("[VoterDAO.login] " + e.getMessage());
        }

        return null; // login failed
    }

    /**
     * addVoter() — Register New Voter
     * ---------------------------------
     * Inserts a new voter record into the `voters` table.
     * Uses PostgreSQL's RETURNING clause to get the auto-generated voter_id.
     * Called by ManageVotersPanel when admin registers a new voter.
     * Returns the generated voter_id so the admin can see the new ID.
     * Returns -1 if the insert fails (e.g. duplicate username).
     *
     * @param v  the Voter object containing all registration details
     * @return   the generated voter_id, or -1 on failure
     */
    public int addVoter(Voter v) {

        // RETURNING voter_id tells PostgreSQL to send back the generated ID
        String sql = "INSERT INTO voters (full_name, username, password, email, has_voted) " +
                     "VALUES (?,?,?,?,?) RETURNING voter_id";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {

            // Bind all voter fields to the INSERT statement
            ps.setString(1, v.getFullName());
            ps.setString(2, v.getUsername());
            ps.setString(3, v.getPassword());
            ps.setString(4, v.getEmail());
            ps.setBoolean(5, false); // new voter has NOT voted yet

            // executeQuery() is used (not executeUpdate) because of RETURNING clause
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1); // return the generated voter_id
            }

        } catch (SQLException e) {
            System.err.println("[VoterDAO.addVoter] " + e.getMessage());
        }

        return -1; // insert failed
    }

    /**
     * updateVoter() — Edit Voter Details
     * ------------------------------------
     * Updates an existing voter's full_name, username, password, and email.
     * Does NOT change the has_voted flag (voting status is never edited manually).
     * Called by ManageVotersPanel when admin clicks "Edit Selected" and saves.
     *
     * @param v  the Voter object with updated values and existing voter_id
     * @return   true if update succeeded, false otherwise
     */
    public boolean updateVoter(Voter v) {

        // SQL: update voter details by voter_id
        String sql = "UPDATE voters SET full_name=?, username=?, password=?, email=? " +
                     "WHERE voter_id=?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, v.getFullName());
            ps.setString(2, v.getUsername());
            ps.setString(3, v.getPassword());
            ps.setString(4, v.getEmail());
            ps.setInt(5, v.getVoterId()); // identify which voter to update

            return ps.executeUpdate() > 0; // true = 1 row updated

        } catch (SQLException e) {
            System.err.println("[VoterDAO.updateVoter] " + e.getMessage());
        }

        return false;
    }

    /**
     * deleteVoter() — Remove a Voter
     * --------------------------------
     * Deletes a voter record from the `voters` table by voter_id.
     * Called by ManageVotersPanel when admin clicks "Delete Selected".
     * The foreign key ON DELETE CASCADE in the `votes` table ensures
     * any votes cast by this voter are also deleted automatically.
     *
     * @param voterId  the ID of the voter to delete
     * @return         true if deletion succeeded, false otherwise
     */
    public boolean deleteVoter(int voterId) {

        String sql = "DELETE FROM voters WHERE voter_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[VoterDAO.deleteVoter] " + e.getMessage());
        }

        return false;
    }

    /**
     * getAllVoters() — Fetch All Voters
     * ----------------------------------
     * Retrieves every voter from the `voters` table ordered by voter_id.
     * Called by ManageVotersPanel to populate the voters table on screen.
     * Returns an empty list if no voters exist or on error.
     *
     * @return  a List of all Voter objects in the database
     */
    public List<Voter> getAllVoters() {

        List<Voter> list = new ArrayList<>();
        String sql = "SELECT * FROM voters ORDER BY voter_id";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            // Loop through every row and convert each to a Voter object
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            System.err.println("[VoterDAO.getAllVoters] " + e.getMessage());
        }

        return list;
    }

    /**
     * getVoterById() — Find One Voter
     * ---------------------------------
     * Retrieves a single voter record by their voter_id.
     * Useful for looking up a specific voter's details.
     *
     * @param voterId  the ID of the voter to find
     * @return         Voter object if found, null if not found
     */
    public Voter getVoterById(int voterId) {

        String sql = "SELECT * FROM voters WHERE voter_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }

        } catch (SQLException e) {
            System.err.println("[VoterDAO.getVoterById] " + e.getMessage());
        }

        return null;
    }

    /**
     * markAsVoted() — Flag Voter as Voted
     * -------------------------------------
     * Sets has_voted = TRUE for a specific voter after they cast their vote.
     * This is also handled inside VoteDAO.castVote() as part of the transaction,
     * but this method is available for standalone use if needed.
     *
     * @param voterId  the ID of the voter who just voted
     * @return         true if update succeeded
     */
    public boolean markAsVoted(int voterId) {

        String sql = "UPDATE voters SET has_voted = TRUE WHERE voter_id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[VoterDAO.markAsVoted] " + e.getMessage());
        }

        return false;
    }

    /**
     * resetAllVotes() — Reset Voter Voting Status
     * ---------------------------------------------
     * Sets has_voted = FALSE for ALL voters in the table.
     * Called during election reset (admin clicks "Reset Election").
     * This allows all voters to vote again in the next election.
     *
     * @return  true if reset succeeded
     */
    public boolean resetAllVotes() {

        // No WHERE clause — updates every single voter row
        String sql = "UPDATE voters SET has_voted = FALSE";

        try (Statement st = DBConnection.getConnection().createStatement()) {
            st.executeUpdate(sql);
            return true;

        } catch (SQLException e) {
            System.err.println("[VoterDAO.resetAllVotes] " + e.getMessage());
        }

        return false;
    }

    /**
     * mapRow() — ResultSet to Voter Object
     * --------------------------------------
     * Private helper that converts a single ResultSet row into a Voter object.
     * Called by every method that reads voter data from the database.
     *
     * @param rs  the ResultSet positioned at the current row
     * @return    a Voter object populated with the row's column values
     */
    private Voter mapRow(ResultSet rs) throws SQLException {
        return new Voter(
            rs.getInt("voter_id"),        // unique voter ID
            rs.getString("full_name"),    // voter's full name
            rs.getString("username"),     // login username
            rs.getString("password"),     // login password
            rs.getString("email"),        // email address
            rs.getBoolean("has_voted")    // true if already voted
        );
    }
}
