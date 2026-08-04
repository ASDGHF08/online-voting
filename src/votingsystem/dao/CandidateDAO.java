package votingsystem.dao;

import votingsystem.db.DBConnection;
import votingsystem.model.Candidate;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-access operations for the `candidates` table.
 */
public class CandidateDAO {

    /** Insert a new candidate. Returns the generated ID, or -1 on failure. */
    public int addCandidate(Candidate c) {
        // PostgreSQL: use RETURNING to get the generated primary key
        String sql = "INSERT INTO candidates (candidate_name, party, position, votes) VALUES (?,?,?,0) RETURNING candidate_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getCandidateName());
            ps.setString(2, c.getParty());
            ps.setString(3, c.getPosition());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.addCandidate] " + e.getMessage());
        }
        return -1;
    }

    /** Update candidate details (name, party, position). Does NOT touch vote count. */
    public boolean updateCandidate(Candidate c) {
        String sql = "UPDATE candidates SET candidate_name=?, party=?, position=? WHERE candidate_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getCandidateName());
            ps.setString(2, c.getParty());
            ps.setString(3, c.getPosition());
            ps.setInt(4, c.getCandidateId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.updateCandidate] " + e.getMessage());
        }
        return false;
    }

    /** Delete a candidate by ID. */
    public boolean deleteCandidate(int candidateId) {
        String sql = "DELETE FROM candidates WHERE candidate_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.deleteCandidate] " + e.getMessage());
        }
        return false;
    }

    /** Fetch all candidates ordered by votes descending (useful for results). */
    public List<Candidate> getAllCandidates() {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidates ORDER BY candidate_id";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.getAllCandidates] " + e.getMessage());
        }
        return list;
    }

    /** Fetch all candidates sorted by votes descending (for result display). */
    public List<Candidate> getCandidatesRanked() {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidates ORDER BY votes DESC, candidate_name ASC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.getCandidatesRanked] " + e.getMessage());
        }
        return list;
    }

    /** Increment the vote count for one candidate. */
    public boolean incrementVote(int candidateId) {
        String sql = "UPDATE candidates SET votes = votes + 1 WHERE candidate_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.incrementVote] " + e.getMessage());
        }
        return false;
    }

    /** Reset every candidate's vote count to zero. */
    public boolean resetAllVotes() {
        String sql = "UPDATE candidates SET votes = 0";
        try (Statement st = DBConnection.getConnection().createStatement()) {
            st.executeUpdate(sql);
            return true;
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.resetAllVotes] " + e.getMessage());
        }
        return false;
    }

    /** Total votes cast across all candidates. */
    public int getTotalVotes() {
        String sql = "SELECT COALESCE(SUM(votes), 0) FROM candidates";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.getTotalVotes] " + e.getMessage());
        }
        return 0;
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Candidate mapRow(ResultSet rs) throws SQLException {
        return new Candidate(
            rs.getInt("candidate_id"),
            rs.getString("candidate_name"),
            rs.getString("party"),
            rs.getString("position"),
            rs.getInt("votes")
        );
    }
}
