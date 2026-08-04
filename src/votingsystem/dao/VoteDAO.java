package votingsystem.dao;

import votingsystem.db.DBConnection;
import votingsystem.model.Vote;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data-access operations for the `votes` table.
 * Casting a vote is an atomic operation: insert into votes AND increment
 * the candidate counter AND mark the voter — all in one transaction.
 */
public class VoteDAO {

    private final VoterDAO     voterDAO     = new VoterDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();

    /**
     * Cast a vote.  Wraps the three DB writes in a single transaction so that
     * either all succeed or none do.
     *
     * @return true on success, false if the voter already voted or on any error.
     */
    public boolean castVote(int voterId, int candidateId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false);

            // 1. Guard: has this voter already voted?
            String checkSql = "SELECT has_voted FROM voters WHERE voter_id = ? FOR UPDATE";
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setInt(1, voterId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next() || rs.getBoolean("has_voted")) {
                        conn.rollback();
                        return false;       // voter not found or already voted
                    }
                }
            }

            // 2. Insert vote record
            String insertSql = "INSERT INTO votes (voter_id, candidate_id, vote_time) VALUES (?, ?, NOW())";
            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                ins.setInt(1, voterId);
                ins.setInt(2, candidateId);
                ins.executeUpdate();
            }

            // 3. Increment candidate vote count
            String incrSql = "UPDATE candidates SET votes = votes + 1 WHERE candidate_id = ?";
            try (PreparedStatement incr = conn.prepareStatement(incrSql)) {
                incr.setInt(1, candidateId);
                incr.executeUpdate();
            }

            // 4. Mark voter as having voted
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
     * Delete all vote records (used during election reset).
     */
    public boolean clearAllVotes() {
        String sql = "DELETE FROM votes";
        try (Statement st = DBConnection.getConnection().createStatement()) {
            st.executeUpdate(sql);
            return true;
        } catch (SQLException e) {
            System.err.println("[VoteDAO.clearAllVotes] " + e.getMessage());
        }
        return false;
    }

    /** Total number of votes cast (rows in the votes table). */
    public int getTotalVotesCast() {
        String sql = "SELECT COUNT(*) FROM votes";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[VoteDAO.getTotalVotesCast] " + e.getMessage());
        }
        return 0;
    }
}
