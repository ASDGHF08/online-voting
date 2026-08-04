-- ============================================================
--  Online Voting Management System - Database Schema
--  Database: PostgreSQL
-- ============================================================

-- Run this file against your PostgreSQL server:
--   psql -U postgres -f sql/schema.sql
-- Or paste into pgAdmin's Query Tool.

-- Create database (run separately as superuser if it doesn't exist yet)
-- CREATE DATABASE voting_system;

-- Connect to the database before running the rest:
-- \c voting_system

-- ----------------------------------------------------------------
-- Table: admin
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin (
    admin_id  SERIAL       PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL
);

-- Default admin account  (username: admin / password: admin123)
INSERT INTO admin (username, password)
VALUES ('admin', 'admin123')
ON CONFLICT (username) DO NOTHING;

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
-- Table: candidates
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS candidates (
    candidate_id   SERIAL       PRIMARY KEY,
    candidate_name VARCHAR(100) NOT NULL,
    party          VARCHAR(100) NOT NULL,
    position       VARCHAR(100) NOT NULL,
    votes          INT          NOT NULL DEFAULT 0
);

-- ----------------------------------------------------------------
-- Table: votes
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS votes (
    vote_id      SERIAL    PRIMARY KEY,
    voter_id     INT       NOT NULL,
    candidate_id INT       NOT NULL,
    vote_time    TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_votes_voter     FOREIGN KEY (voter_id)     REFERENCES voters(voter_id)         ON DELETE CASCADE,
    CONSTRAINT fk_votes_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE,
    CONSTRAINT uq_one_vote_per_voter UNIQUE (voter_id)
);

-- ----------------------------------------------------------------
-- Table: election_status  (single-row control table)
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS election_status (
    id     INT         PRIMARY KEY DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED'
    -- Values: NOT_STARTED | ONGOING | ENDED
);

INSERT INTO election_status (id, status)
VALUES (1, 'NOT_STARTED')
ON CONFLICT (id) DO NOTHING;
