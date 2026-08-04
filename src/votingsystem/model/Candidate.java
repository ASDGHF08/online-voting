package votingsystem.model;

/**
 * Represents a row in the `candidates` table.
 */
public class Candidate {

    private int    candidateId;
    private String candidateName;
    private String party;
    private String position;
    private int    votes;

    public Candidate() {}

    public Candidate(int candidateId, String candidateName,
                     String party, String position, int votes) {
        this.candidateId   = candidateId;
        this.candidateName = candidateName;
        this.party         = party;
        this.position      = position;
        this.votes         = votes;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int    getCandidateId()   { return candidateId;   }
    public String getCandidateName() { return candidateName; }
    public String getParty()         { return party;         }
    public String getPosition()      { return position;      }
    public int    getVotes()         { return votes;         }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setCandidateId(int candidateId)       { this.candidateId   = candidateId;   }
    public void setCandidateName(String candidateName){ this.candidateName = candidateName; }
    public void setParty(String party)                { this.party         = party;         }
    public void setPosition(String position)          { this.position      = position;      }
    public void setVotes(int votes)                   { this.votes         = votes;         }

    /** Display-friendly label shown inside the voting ballot table. */
    @Override
    public String toString() {
        return candidateName + " (" + party + ") — " + position;
    }
}
