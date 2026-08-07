package backend.model;

/**
 * Represents a row in the `candidates` table.
 * Now includes election_id (scoped per election) and photo_path (candidate photo).
 */
public class Candidate {

    private int    candidateId;
    private int    electionId;     // which election this candidate belongs to
    private String candidateName;
    private String party;
    private String position;
    private String photoPath;      // file path to candidate photo (can be null)
    private int    votes;

    public Candidate() {}

    public Candidate(int candidateId, int electionId, String candidateName,
                     String party, String position, String photoPath, int votes) {
        this.candidateId   = candidateId;
        this.electionId    = electionId;
        this.candidateName = candidateName;
        this.party         = party;
        this.position      = position;
        this.photoPath     = photoPath;
        this.votes         = votes;
    }

    public int    getCandidateId()   { return candidateId;   }
    public int    getElectionId()    { return electionId;    }
    public String getCandidateName() { return candidateName; }
    public String getParty()         { return party;         }
    public String getPosition()      { return position;      }
    public String getPhotoPath()     { return photoPath;     }
    public int    getVotes()         { return votes;         }

    public void setCandidateId(int candidateId)        { this.candidateId   = candidateId;   }
    public void setElectionId(int electionId)          { this.electionId    = electionId;    }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }
    public void setParty(String party)                 { this.party         = party;         }
    public void setPosition(String position)           { this.position      = position;      }
    public void setPhotoPath(String photoPath)         { this.photoPath     = photoPath;     }
    public void setVotes(int votes)                    { this.votes         = votes;         }

    @Override
    public String toString() {
        return candidateName + " (" + party + ") — " + position;
    }
}
