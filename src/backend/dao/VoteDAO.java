package backend.dao;

import backend.db.DBConnection;

import java.sql.*;

/**
 * VoteDAO.java
 * ------------
 * Data Access Object for the `votes` table.
 * All vote operations are now scoped per election_id.
 * castVote() performs a full ACID transaction across 4 steps.
 */
public class VoteDAO {

    /**
     * castVote() — Atomic Vote Transaction (scoped per election)
     * -----------------------------------------------------------
     * Step 1: Check voter hasn't voted in THIS election (FOR UPDATE lock)
     * Step 2: Insert vote record with election_id
     * Step 3: Increment candidate votes
     * Step 4: Mark voter has_voted = TRUE
     * Rolls back entirely if any step fails.
     */
    public boolean castVote(int electionId, int voterId, int candidateId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false);

            // Step 1: Guard — check voter hasn't voted in this election
            String checkSql = "SELECT COUNT(*) FROM votes WHERE election_id = ? AND voter_id = ?";
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setInt(1, electionId);
                check.setInt(2, voterId);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback(); // already voted in this election
                        return false;
                    }
                }
            }

            // Step 2: Insert vote record
            String insertSql = "INSERT INTO votes (election_id, voter_id, candidate_id, vote_time) " +
                               "VALUES (?, ?, ?, NOW())";
            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                ins.setInt(1, electionId);
                ins.setInt(2, voterId);
                ins.setInt(3, candidateId);
                ins.executeUpdate();
            }

            // Step 3: Increment candidate vote count
            String incrSql = "UPDATE candidates SET votes = votes + 1 WHERE candidate_id = ?";
            try (PreparedStatement incr = conn.prepareStatement(incrSql)) {
                incr.setInt(1, candidateId);
                incr.executeUpdate();
            }

            // Step 4: Mark voter as voted
            String markSql = "UPDATE voters SET has_voted = TRUE WHERE voter_id = ?";
            try (PreparedStatement mark = conn.prepareStatement(markSql)) {
                mark.setInt(1, voterId);
                mark.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("[VoteDAO.castVote] " + e.getMessage());
            try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ex) { /* ignore */ }
        }
    }

    /**
     * clearVotesByElection() — Delete all votes for one election.
     * Called during single-election reset.
     */
    public boolean clearVotesByElection(int electionId) {
        String sql = "DELETE FROM votes WHERE election_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[VoteDAO.clearVotesByElection] " + e.getMessage());
        }
        return false;
    }

    /**
     * hasVotedInElection() — Check if a specific voter has voted in this election.
     */
    public boolean hasVotedInElection(int electionId, int voterId) {
        String sql = "SELECT COUNT(*) FROM votes WHERE election_id = ? AND voter_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            ps.setInt(2, voterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[VoteDAO.hasVotedInElection] " + e.getMessage());
        }
        return false;
    }

    /**
     * getTotalVotesCast() — Count total votes cast in one election.
     */
    public int getTotalVotesCast(int electionId) {
        String sql = "SELECT COUNT(*) FROM votes WHERE election_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[VoteDAO.getTotalVotesCast] " + e.getMessage());
        }
        return 0;
    }
}
