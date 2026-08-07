package backend.dao;

import backend.db.DBConnection;
import backend.model.Candidate;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CandidateDAO.java
 * -----------------
 * Data Access Object for the `candidates` table.
 * All operations are now scoped by election_id.
 * Also handles photo_path for candidate photo storage.
 */
public class CandidateDAO {

    /**
     * addCandidate() — Register New Candidate for a specific election.
     * Returns the generated candidate_id, or -1 on failure.
     */
    public int addCandidate(Candidate c) {
        String sql = "INSERT INTO candidates (election_id, candidate_name, party, position, photo_path, votes) " +
                     "VALUES (?,?,?,?,?,0) RETURNING candidate_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, c.getElectionId());
            ps.setString(2, c.getCandidateName());
            ps.setString(3, c.getParty());
            ps.setString(4, c.getPosition());
            ps.setString(5, c.getPhotoPath()); // can be null
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.addCandidate] " + e.getMessage());
        }
        return -1;
    }

    /**
     * updateCandidate() — Edit Candidate Details including photo_path.
     */
    public boolean updateCandidate(Candidate c) {
        String sql = "UPDATE candidates SET candidate_name=?, party=?, position=?, photo_path=? " +
                     "WHERE candidate_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getCandidateName());
            ps.setString(2, c.getParty());
            ps.setString(3, c.getPosition());
            ps.setString(4, c.getPhotoPath());
            ps.setInt(5, c.getCandidateId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.updateCandidate] " + e.getMessage());
        }
        return false;
    }

    /**
     * deleteCandidate() — Remove a Candidate by ID.
     */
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

    /**
     * getCandidatesByElection() — Fetch All Candidates for a specific election.
     * Used in admin panel and voter ballot screen.
     */
    public List<Candidate> getCandidatesByElection(int electionId) {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidates WHERE election_id = ? ORDER BY candidate_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.getCandidatesByElection] " + e.getMessage());
        }
        return list;
    }

    /**
     * getCandidatesRanked() — Fetch Candidates sorted by votes DESC for results.
     */
    public List<Candidate> getCandidatesRanked(int electionId) {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidates WHERE election_id = ? ORDER BY votes DESC, candidate_name ASC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.getCandidatesRanked] " + e.getMessage());
        }
        return list;
    }

    /**
     * resetAllVotes() — Reset vote counts for all candidates in an election.
     */
    public boolean resetAllVotes(int electionId) {
        String sql = "UPDATE candidates SET votes = 0 WHERE election_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.resetAllVotes] " + e.getMessage());
        }
        return false;
    }

    /**
     * getTotalVotes() — Sum of all votes in a specific election.
     */
    public int getTotalVotes(int electionId) {
        String sql = "SELECT COALESCE(SUM(votes), 0) FROM candidates WHERE election_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[CandidateDAO.getTotalVotes] " + e.getMessage());
        }
        return 0;
    }

    private Candidate mapRow(ResultSet rs) throws SQLException {
        return new Candidate(
            rs.getInt("candidate_id"),
            rs.getInt("election_id"),
            rs.getString("candidate_name"),
            rs.getString("party"),
            rs.getString("position"),
            rs.getString("photo_path"),   // may be null if no photo uploaded
            rs.getInt("votes")
        );
    }
}
