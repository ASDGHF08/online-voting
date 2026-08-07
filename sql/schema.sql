-- ============================================================
--  Online Voting Management System - Database Schema v2
--  Database: PostgreSQL
--  Features: Multiple Elections, Candidate Photos,
--            Audit Log, OTP Verification
-- ============================================================

-- CREATE DATABASE voting_system;
-- \c voting_system

-- ----------------------------------------------------------------
-- Table: admin
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin (
    admin_id  SERIAL       PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL
);

INSERT INTO admin (username, password)
VALUES ('admin', 'admin123')
ON CONFLICT (username) DO NOTHING;

-- ----------------------------------------------------------------
-- Table: elections  (NEW — supports multiple elections)
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS elections (
    election_id   SERIAL       PRIMARY KEY,
    election_name VARCHAR(200) NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'NOT_STARTED',
    -- Values: NOT_STARTED | ONGOING | ENDED
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Default first election
INSERT INTO elections (election_name, status)
VALUES ('General Election 2024', 'NOT_STARTED')
ON CONFLICT DO NOTHING;

-- ----------------------------------------------------------------
-- Table: voters
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS voters (
    voter_id  SERIAL       PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL,
    email     VARCHAR(100),
    has_voted BOOLEAN      NOT NULL DEFAULT FALSE
);

-- ----------------------------------------------------------------
-- Table: candidates  (photo_path added for candidate photos)
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS candidates (
    candidate_id   SERIAL       PRIMARY KEY,
    election_id    INT          NOT NULL REFERENCES elections(election_id) ON DELETE CASCADE,
    candidate_name VARCHAR(100) NOT NULL,
    party          VARCHAR(100) NOT NULL,
    position       VARCHAR(100) NOT NULL,
    photo_path     VARCHAR(500),          -- file path to candidate photo
    votes          INT          NOT NULL DEFAULT 0
);

-- ----------------------------------------------------------------
-- Table: votes  (linked to elections)
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS votes (
    vote_id      SERIAL    PRIMARY KEY,
    election_id  INT       NOT NULL REFERENCES elections(election_id) ON DELETE CASCADE,
    voter_id     INT       NOT NULL REFERENCES voters(voter_id)       ON DELETE CASCADE,
    candidate_id INT       NOT NULL REFERENCES candidates(candidate_id) ON DELETE CASCADE,
    vote_time    TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_one_vote_per_voter_per_election UNIQUE (election_id, voter_id)
);

-- ----------------------------------------------------------------
-- Table: audit_log  (NEW — logs every admin action)
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS audit_log (
    log_id      SERIAL       PRIMARY KEY,
    admin_id    INT          REFERENCES admin(admin_id) ON DELETE SET NULL,
    action      VARCHAR(100) NOT NULL,   -- e.g. "ADD_CANDIDATE", "DELETE_VOTER"
    description TEXT,                    -- human-readable detail
    performed_at TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------
-- Table: otp_codes  (NEW — for voter email OTP verification)
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS otp_codes (
    otp_id     SERIAL       PRIMARY KEY,
    voter_id   INT          NOT NULL REFERENCES voters(voter_id) ON DELETE CASCADE,
    otp_code   VARCHAR(6)   NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP    NOT NULL DEFAULT (NOW() + INTERVAL '5 minutes'),
    is_used    BOOLEAN      NOT NULL DEFAULT FALSE
);
