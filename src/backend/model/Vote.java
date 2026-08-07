package backend.model;

import java.time.LocalDateTime;

/**
 * Represents a row in the `votes` table.
 * Now includes election_id — votes are scoped per election.
 */
public class Vote {

    private int           voteId;
    private int           electionId;    // which election this vote belongs to
    private int           voterId;
    private int           candidateId;
    private LocalDateTime voteTime;

    public Vote() {}

    public Vote(int voteId, int electionId, int voterId,
                int candidateId, LocalDateTime voteTime) {
        this.voteId      = voteId;
        this.electionId  = electionId;
        this.voterId     = voterId;
        this.candidateId = candidateId;
        this.voteTime    = voteTime;
    }

    public int           getVoteId()      { return voteId;      }
    public int           getElectionId()  { return electionId;  }
    public int           getVoterId()     { return voterId;     }
    public int           getCandidateId() { return candidateId; }
    public LocalDateTime getVoteTime()    { return voteTime;    }

    public void setVoteId(int voteId)           { this.voteId      = voteId;      }
    public void setElectionId(int electionId)   { this.electionId  = electionId;  }
    public void setVoterId(int voterId)         { this.voterId     = voterId;     }
    public void setCandidateId(int candidateId) { this.candidateId = candidateId; }
    public void setVoteTime(LocalDateTime vt)   { this.voteTime    = vt;          }
}
