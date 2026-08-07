# Online Voting Management System
**Java + Swing + JDBC + PostgreSQL — Desktop Application**

---

## Features

| Feature | Description |
|---|---|
| Multiple Elections | Create and manage separate elections independently |
| Candidate Photos | Upload and display photos on the ballot screen |
| Audit Log | Every admin action is recorded with a timestamp |
| PDF Vote Receipt | Voters can download a PDF receipt after voting |
| OTP Verification | One-time password sent to voter's email before voting |
| Role-based access | Admin and Voter have separate login flows |
| One vote per voter | Enforced by DB UNIQUE constraint + transaction |

---

## Quick Start

### 1. Database Setup
```bash
# Create DB
psql -U postgres -c "CREATE DATABASE voting_system;"

# Run schema
psql -U postgres -d voting_system -f sql/schema.sql
```

### 2. Configure Credentials
**`src/backend/db/DBConnection.java`**
```java
private static final String URL      = "jdbc:postgresql://localhost:5432/voting_system";
private static final String USER     = "postgres";
private static final String PASSWORD = "your_password";
```

**`src/backend/util/OtpUtil.java`** (for OTP emails)
```java
private static final String SENDER_EMAIL    = "youremail@gmail.com";
private static final String SENDER_PASSWORD = "your_gmail_app_password";
```

### 3. Add Required JARs to `lib/`

| JAR | Purpose | Download |
|---|---|---|
| `postgresql-*.jar` | PostgreSQL JDBC driver | https://jdbc.postgresql.org/download/ |
| `javax.mail-*.jar` | OTP email sending | https://eclipse-ee4j.github.io/mail/ |
| `kernel-*.jar` | iText7 PDF (core) | https://mvnrepository.com/artifact/com.itextpdf/itext7-core |
| `layout-*.jar` | iText7 PDF (layout) | same as above |
| `commons-*.jar` | iText7 PDF (commons) | same as above |
| `io-*.jar` | iText7 PDF (io) | same as above |

### 4. Build & Run
```
build.bat    ← compile + package
run.bat      ← launch the app
```

Or compile manually:
```powershell
javac -cp "lib\*" -d out $(Get-ChildItem -Recurse src -Filter *.java | Select-Object -ExpandProperty FullName)
java -cp "out;lib\*" Main
```

---

## Project Structure

```
src/
├── Main.java
├── backend/
│   ├── db/         DBConnection.java
│   ├── model/      Admin, Voter, Candidate, Vote, Election, AuditLog
│   ├── dao/        AdminDAO, VoterDAO, CandidateDAO, VoteDAO,
│   │               ElectionDAO, ElectionStatusDAO, AuditDAO, OtpDAO
│   └── util/       UITheme.java, OtpUtil.java
└── frontend/
    ├── HomeFrame.java
    ├── admin/      AdminLoginFrame, AdminDashboardFrame,
    │               ManageCandidatesPanel, ManageVotersPanel, ResultsPanel
    └── voter/      VoterLoginFrame, VotingFrame, VoteConfirmationFrame

photos/
└── candidates/     ← uploaded candidate photos stored here

sql/
└── schema.sql      ← run this first
lib/                ← place all JARs here
```

---

## Admin Default Login

| Username | Password |
|---|---|
| `admin` | `admin123` |

---

## Voter Login Flow (with OTP)

```
1. Enter username + password
2. System checks election is ONGOING
3. Credentials verified
4. OTP sent to voter's email
5. Voter enters 6-digit code (3 attempts, 5-min expiry)
6. Ballot screen opens
7. Vote cast + PDF receipt downloadable
```

---

## Gmail App Password Setup (for OTP)

1. Go to Google Account → Security → 2-Step Verification → App Passwords
2. Create a new App Password (select "Mail" + "Windows Computer")
3. Copy the 16-character password into `OtpUtil.java`
