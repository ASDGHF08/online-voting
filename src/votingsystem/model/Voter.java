package votingsystem.model;

/**
 * Represents a row in the `voters` table.
 */
public class Voter {

    private int     voterId;
    private String  fullName;
    private String  username;
    private String  password;
    private String  email;
    private boolean hasVoted;

    public Voter() {}

    public Voter(int voterId, String fullName, String username,
                 String password, String email, boolean hasVoted) {
        this.voterId  = voterId;
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.email    = email;
        this.hasVoted = hasVoted;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int     getVoterId()  { return voterId;  }
    public String  getFullName() { return fullName; }
    public String  getUsername() { return username; }
    public String  getPassword() { return password; }
    public String  getEmail()    { return email;    }
    public boolean isHasVoted()  { return hasVoted; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setVoterId(int voterId)      { this.voterId  = voterId;  }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setEmail(String email)       { this.email    = email;    }
    public void setHasVoted(boolean hasVoted){ this.hasVoted = hasVoted; }

    @Override
    public String toString() {
        return "Voter{voterId=" + voterId + ", fullName='" + fullName
                + "', username='" + username + "', hasVoted=" + hasVoted + "}";
    }
}
