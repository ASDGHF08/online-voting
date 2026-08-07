package backend.model;

import java.time.LocalDateTime;

/**
 * Represents a row in the `elections` table.
 * Each election is independent — candidates and votes are scoped per election.
 */
public class Election {

    private int           electionId;
    private String        electionName;
    private String        status;           // NOT_STARTED | ONGOING | ENDED
    private LocalDateTime createdAt;

    public Election() {}

    public Election(int electionId, String electionName,
                    String status, LocalDateTime createdAt) {
        this.electionId   = electionId;
        this.electionName = electionName;
        this.status       = status;
        this.createdAt    = createdAt;
    }

    public int           getElectionId()   { return electionId;   }
    public String        getElectionName() { return electionName; }
    public String        getStatus()       { return status;       }
    public LocalDateTime getCreatedAt()    { return createdAt;    }

    public void setElectionId(int electionId)        { this.electionId   = electionId;   }
    public void setElectionName(String electionName) { this.electionName = electionName; }
    public void setStatus(String status)             { this.status       = status;       }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt    = createdAt;    }

    /** Shown in JComboBox dropdowns for election selection. */
    @Override
    public String toString() {
        return electionName + "  [" + status.replace("_", " ") + "]";
    }
}
