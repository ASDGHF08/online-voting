package backend.dao;

import backend.db.DBConnection;
import backend.model.Election;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ElectionDAO.java
 * ----------------
 * Data Access Object for the `elections` table.
 * Manages creating, switching, and controlling multiple elections.
 */
public class ElectionDAO {

    /**
     * createElection() — Create a New Election
     * Returns the generated election_id, or -1 on failure.
     */
    public int createElection(String electionName) {
        String sql = "INSERT INTO elections (election_name, status) VALUES (?, 'NOT_STARTED') RETURNING election_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, electionName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[ElectionDAO.createElection] " + e.getMessage());
        }
        return -1;
    }

    /**
     * getAllElections() — Fetch All Elections
     * Returns all elections ordered by newest first.
     */
    public List<Election> getAllElections() {
        List<Election> list = new ArrayList<>();
        String sql = "SELECT * FROM elections ORDER BY election_id DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ElectionDAO.getAllElections] " + e.getMessage());
        }
        return list;
    }

    /**
     * getElectionById() — Find One Election by ID
     */
    public Election getElectionById(int electionId) {
        String sql = "SELECT * FROM elections WHERE election_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("[ElectionDAO.getElectionById] " + e.getMessage());
        }
        return null;
    }

    /**
     * setStatus() — Update Election Status
     * Valid values: "NOT_STARTED", "ONGOING", "ENDED"
     */
    public boolean setStatus(int electionId, String status) {
        String sql = "UPDATE elections SET status = ? WHERE election_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, electionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElectionDAO.setStatus] " + e.getMessage());
        }
        return false;
    }

    /**
     * getActiveElection() — Get the currently ONGOING election (if any)
     */
    public Election getActiveElection() {
        String sql = "SELECT * FROM elections WHERE status = 'ONGOING' LIMIT 1";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[ElectionDAO.getActiveElection] " + e.getMessage());
        }
        return null;
    }

    /**
     * deleteElection() — Delete an election and all its data (CASCADE)
     */
    public boolean deleteElection(int electionId) {
        String sql = "DELETE FROM elections WHERE election_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElectionDAO.deleteElection] " + e.getMessage());
        }
        return false;
    }

    private Election mapRow(ResultSet rs) throws SQLException {
        return new Election(
            rs.getInt("election_id"),
            rs.getString("election_name"),
            rs.getString("status"),
            rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
