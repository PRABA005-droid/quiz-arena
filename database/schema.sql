-- ============================================================
-- QUIZ ARENA — DATABASE SCHEMA
-- Run this once, after creating the quiz_arena database:
--   CREATE DATABASE quiz_arena;
--   USE quiz_arena;
--   SOURCE schema.sql;
-- ============================================================

CREATE DATABASE IF NOT EXISTS quiz_arena
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE quiz_arena;

DROP TABLE IF EXISTS player_answers;
DROP TABLE IF EXISTS quiz_results;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS players;

-- ------------------------------------------------------------
-- players
-- ------------------------------------------------------------
CREATE TABLE players (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- questions
-- ------------------------------------------------------------
CREATE TABLE questions (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_text   TEXT NOT NULL,
    option_a        VARCHAR(255) NOT NULL,
    option_b        VARCHAR(255) NOT NULL,
    option_c        VARCHAR(255) NOT NULL,
    option_d        VARCHAR(255) NOT NULL,
    correct_answer  CHAR(1) NOT NULL,
    explanation     TEXT NULL,
    category        VARCHAR(50) NOT NULL,
    difficulty      VARCHAR(20) NOT NULL,
    points          INT NOT NULL DEFAULT 100,
    CONSTRAINT chk_correct_answer CHECK (correct_answer IN ('A','B','C','D')),
    CONSTRAINT chk_difficulty CHECK (difficulty IN ('Easy','Medium','Hard'))
) ENGINE=InnoDB;

CREATE INDEX idx_questions_category ON questions (category);
CREATE INDEX idx_questions_difficulty ON questions (difficulty);

-- ------------------------------------------------------------
-- quiz_results
-- ------------------------------------------------------------
CREATE TABLE quiz_results (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_id         BIGINT NOT NULL,
    score             INT NOT NULL DEFAULT 0,
    total_questions   INT NOT NULL DEFAULT 0,
    correct_answers   INT NOT NULL DEFAULT 0,
    wrong_answers     INT NOT NULL DEFAULT 0,
    unanswered        INT NOT NULL DEFAULT 0,
    best_streak       INT NOT NULL DEFAULT 0,
    time_taken        INT NOT NULL DEFAULT 0,
    category          VARCHAR(50) NULL,
    difficulty        VARCHAR(20) NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_result_player FOREIGN KEY (player_id) REFERENCES players (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_results_score ON quiz_results (score DESC);
CREATE INDEX idx_results_created_at ON quiz_results (created_at);

-- ------------------------------------------------------------
-- player_answers
-- ------------------------------------------------------------
CREATE TABLE player_answers (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    result_id         BIGINT NOT NULL,
    question_id       BIGINT NOT NULL,
    selected_answer   CHAR(1) NULL,
    correct_answer    CHAR(1) NOT NULL,
    is_correct        BOOLEAN NOT NULL DEFAULT FALSE,
    points_earned     INT NOT NULL DEFAULT 0,
    response_time     INT NOT NULL DEFAULT 0,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_answer_result FOREIGN KEY (result_id) REFERENCES quiz_results (id) ON DELETE CASCADE,
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_answers_result ON player_answers (result_id);
