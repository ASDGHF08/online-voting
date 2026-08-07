package backend.model;

import java.time.LocalDateTime;

/**
 * Represents a row in the `audit_log` table.
 * Records every significant admin action with a timestamp.
 */
public class AuditLog {

    private int           logId;
    private int           adminId;
    private String        action;       // e.g. "ADD_CANDIDATE", "DELETE_VOTER", "START_ELECTION"
    private String        description;  // human-readable detail
    private LocalDateTime performedAt;

    public AuditLog() {}

    public AuditLog(int logId, int adminId, String action,
                    String description, LocalDateTime performedAt) {
        this.logId       = logId;
        this.adminId     = adminId;
        this.action      = action;
        this.description = description;
        this.performedAt = performedAt;
    }

    public int           getLogId()       { return logId;       }
    public int           getAdminId()     { return adminId;     }
    public String        getAction()      { return action;      }
    public String        getDescription() { return description; }
    public LocalDateTime getPerformedAt() { return performedAt; }

    public void setLogId(int logId)              { this.logId       = logId;       }
    public void setAdminId(int adminId)          { this.adminId     = adminId;     }
    public void setAction(String action)         { this.action      = action;      }
    public void setDescription(String desc)      { this.description = desc;        }
    public void setPerformedAt(LocalDateTime dt) { this.performedAt = dt;          }
}
