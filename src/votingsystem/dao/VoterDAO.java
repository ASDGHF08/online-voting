package votingsystem.dao;

import votingsystem.db.DBConnection;
import votingsystem.model.Voter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-access operations for the `voters` table.
 */
public class VoterDAO {

    /** Authenticate a voter by username and password. */
    public Voter login(String username, String password) {
        String sql = "SELECT * FROM voters WHERE username = ? AND password = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("[VoterDAO.login] " + e.getMessage());
        }
        return null;
    }

    /** Insert a new voter. Returns the generated voter_id, or -1 on failure. */
    public int addVoter(Voter v) {
        // PostgreSQL: use RETURNING to get the generated primary key
        String sql = "INSERT INTO voters (full_name, username, password, email, has_voted) VALUES (?,?,?,?,?) RETURNING voter_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, v.getFullName());
            ps.setString(2, v.getUsername());
            ps.setString(3, v.getPassword());
            ps.setString(4, v.getEmail());
            ps.setBoolean(5, false);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[VoterDAO.addVoter] " + e.getMessage());
        }
        return -1;
    }

    /** Update voter details (does NOT change has_voted flag). */
    public boolean updateVoter(Voter v) {
        String sql = "UPDATE voters SET full_name=?, username=?, password=?, email=? WHERE voter_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, v.getFullName());
            ps.setString(2, v.getUsername());
            ps.setString(3, v.getPassword());
            ps.setString(4, v.getEmail());
            ps.setInt(5, v.getVoterId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[VoterDAO.updateVoter] " + e.getMessage());
        }
        return false;
    }

    /** Delete a voter by ID. */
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

    /** Fetch every voter. */
    public List<Voter> getAllVoters() {
        List<Voter> list = new ArrayList<>();
        String sql = "SELECT * FROM voters ORDER BY voter_id";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[VoterDAO.getAllVoters] " + e.getMessage());
        }
        return list;
    }

    /** Look up a single voter by ID. */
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

    /** Mark a voter as having voted. */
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

    /** Reset has_voted for all voters (used when admin resets the election). */
    public boolean resetAllVotes() {
        String sql = "UPDATE voters SET has_voted = FALSE";
        try (Statement st = DBConnection.getConnection().createStatement()) {
            st.executeUpdate(sql);
            return true;
        } catch (SQLException e) {
            System.err.println("[VoterDAO.resetAllVotes] " + e.getMessage());
        }
        return false;
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Voter mapRow(ResultSet rs) throws SQLException {
        return new Voter(
            rs.getInt("voter_id"),
            rs.getString("full_name"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("email"),
            rs.getBoolean("has_voted")
        );
    }
}
