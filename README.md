# Online Voting Management System
**Java + Swing + JDBC + PostgreSQL — Desktop Application**

---

## Quick Start

### 1. Database Setup

Create the database in PostgreSQL, then run the schema script:

```bash
# In psql or pgAdmin — create the database first (one-time)
CREATE DATABASE voting_system;

# Then run the schema (from terminal)
psql -U postgres -d voting_system -f sql/schema.sql
```

Or open `sql/schema.sql` in **pgAdmin → Query Tool** (connected to `voting_system`) and execute it.

A default admin account is inserted automatically:

| Username | Password  |
|----------|-----------|
| `admin`  | `admin123`|

### 2. Configure Database Credentials

Open `src/votingsystem/db/DBConnection.java` and update:

```java
private static final String URL      = "jdbc:postgresql://localhost:5432/voting_system";
private static final String USER     = "postgres";   // your PostgreSQL username
private static final String PASSWORD = "";           // your PostgreSQL password
```

### 3. Add PostgreSQL JDBC Driver JAR

Download **postgresql-\*.jar** from:  
https://jdbc.postgresql.org/download/

Place the `.jar` file inside the `lib/` folder.

### 4. Build & Run

**Windows:**
```
build.bat    ← compiles and packages VotingSystem.jar
run.bat      ← launches the application
```

**Linux / macOS:**
```bash
chmod +x build.sh
./build.sh
java -cp "VotingSystem.jar:lib/<postgresql-driver>.jar" votingsystem.Main
```

**From an IDE (NetBeans / Eclipse / IntelliJ):**
1. Create a new Java project pointing at the `src/` folder.
2. Add `lib/postgresql-*.jar` to the project's classpath / libraries.
3. Set `votingsystem.Main` as the main class.
4. Run.

---

## Project Structure

```
Online-Voting Application/
├── src/
│   └── votingsystem/
│       ├── Main.java                        ← Entry point
│       ├── db/
│       │   └── DBConnection.java            ← JDBC connection manager
│       ├── model/
│       │   ├── Admin.java
│       │   ├── Voter.java
│       │   ├── Candidate.java
│       │   └── Vote.java
│       ├── dao/
│       │   ├── AdminDAO.java
│       │   ├── VoterDAO.java
│       │   ├── CandidateDAO.java
│       │   ├── VoteDAO.java                 ← Transactional vote casting
│       │   └── ElectionStatusDAO.java
│       ├── ui/
│       │   ├── HomeFrame.java               ← Landing / role selection
│       │   ├── admin/
│       │   │   ├── AdminLoginFrame.java
│       │   │   ├── AdminDashboardFrame.java ← Sidebar + CardLayout dashboard
│       │   │   ├── ManageCandidatesPanel.java
│       │   │   ├── ManageVotersPanel.java
│       │   │   └── ResultsPanel.java        ← Bar chart results
│       │   └── voter/
│       │       ├── VoterLoginFrame.java
│       │       ├── VotingFrame.java         ← Ballot screen
│       │       └── VoteConfirmationFrame.java
│       └── util/
│           └── UITheme.java                 ← Centralised colours & fonts
├── sql/
│   └── schema.sql                           ← PostgreSQL schema + seed data
├── lib/                                     ← Place postgresql-*.jar here
├── build.bat                                ← Windows build script
├── run.bat                                  ← Windows run script
└── build.sh                                 ← Linux/macOS build script
```

---

## Application Flow

```
HomeFrame  (role selection)
    │
    ├─── Admin ──► AdminLoginFrame
    │                   │
    │             AdminDashboardFrame
    │               ├── ManageCandidatesPanel   (Add / Edit / Delete)
    │               ├── ManageVotersPanel        (Register / Edit / Delete)
    │               ├── ResultsPanel             (Live results + bar chart)
    │               └── Election Control sidebar (Start / End / Reset)
    │
    └─── Voter ──► VoterLoginFrame
                        │  (checks election ONGOING + not already voted)
                   VotingFrame  (ballot)
                        │  (transactional vote)
                   VoteConfirmationFrame  (receipt)
```

---

## Technologies

| Technology    | Purpose                    |
|---------------|----------------------------|
| Java 11+      | Application development    |
| Java Swing    | Desktop GUI                |
| JDBC          | Database connectivity      |
| PostgreSQL 14+| Relational database        |

---

## Key PostgreSQL Differences (vs MySQL)

| Feature            | MySQL              | PostgreSQL (this project) |
|--------------------|--------------------|---------------------------|
| Auto-increment     | `AUTO_INCREMENT`   | `SERIAL`                  |
| Date/time type     | `DATETIME`         | `TIMESTAMP`               |
| Upsert / ignore    | `ON DUPLICATE KEY UPDATE` | `ON CONFLICT DO NOTHING` |
| Generated key      | `RETURN_GENERATED_KEYS` | `RETURNING id` clause |
| JDBC driver class  | `com.mysql.cj.jdbc.Driver` | `org.postgresql.Driver` |
| JDBC URL           | `jdbc:mysql://...` | `jdbc:postgresql://...`   |

---

## Security Features

- Role-based access (Admin vs Voter).
- Each voter can vote **exactly once** (enforced by DB `UNIQUE` constraint + transaction).
- Voting blocked when election is `NOT_STARTED` or `ENDED`.
- Admin election reset clears all vote data atomically.
- Input validation on all forms before any DB write.

---

## Default Credentials

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | `admin`  | `admin123`|

Change the admin password from the dashboard after first login.
