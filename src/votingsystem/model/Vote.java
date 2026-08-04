package votingsystem.model;

import java.time.LocalDateTime;

/**
 * Represents a row in the `votes` table.
 */
public class Vote {

    private int           voteId;
    private int           voterId;
    private int           candidateId;
    private LocalDateTime voteTime;

    public Vote() {}

    public Vote(int voteId, int voterId, int candidateId, LocalDateTime voteTime) {
        this.voteId      = voteId;
        this.voterId     = voterId;
        this.candidateId = candidateId;
        this.voteTime    = voteTime;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int           getVoteId()      { return voteId;      }
    public int           getVoterId()     { return voterId;     }
    public int           getCandidateId() { return candidateId; }
    public LocalDateTime getVoteTime()    { return voteTime;    }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setVoteId(int voteId)           { this.voteId      = voteId;      }
    public void setVoterId(int voterId)         { this.voterId     = voterId;     }
    public void setCandidateId(int candidateId) { this.candidateId = candidateId; }
    public void setVoteTime(LocalDateTime vt)   { this.voteTime    = vt;          }

    @Override
    public String toString() {
        return "Vote{voteId=" + voteId + ", voterId=" + voterId
                + ", candidateId=" + candidateId + ", voteTime=" + voteTime + "}";
    }
}
