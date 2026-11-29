-- =====================================================================
--  EcoSchool - MS4 scoring - MySQL database
--  One database per microservice: no foreign key to other services' tables.
--  pupil_id and class_id are plain identifiers owned by MS1 (school-class);
--  VARCHAR works for numeric ids and for UUIDs.
--
--  Run with:  mysql -u root -p < scoring_db.sql
--  (or paste it in phpMyAdmin / MySQL Workbench)
--  Warning: the script drops the tables, so it resets all the data.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS scoring_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE scoring_db;

-- Drop in reverse order of the foreign keys
DROP TABLE IF EXISTS pupil_badge;
DROP TABLE IF EXISTS score_entry;
DROP TABLE IF EXISTS badge;

-- ---------------------------------------------------------------------
--  Table: badge (badge catalogue)
--  required_points > 0 : awarded automatically when the pupil's total reaches it
--  required_points = 0 : special badge, awarded manually only
-- ---------------------------------------------------------------------
CREATE TABLE badge (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    code            VARCHAR(50)  NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(255),
    required_points INT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_badge PRIMARY KEY (id),
    CONSTRAINT uq_badge_code UNIQUE (code),
    CONSTRAINT uq_badge_name UNIQUE (name),
    CONSTRAINT chk_badge_required_points CHECK (required_points >= 0)
);

-- ---------------------------------------------------------------------
--  Table: score_entry (one row per points gain = history)
--  source_type + source_id identify the event received from MS2 or MS3:
--  the same event is counted only once.
-- ---------------------------------------------------------------------
CREATE TABLE score_entry (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    pupil_id    VARCHAR(64) NOT NULL,
    class_id    VARCHAR(64) NOT NULL,
    source_type VARCHAR(20) NOT NULL,
    source_id   VARCHAR(64) NOT NULL,
    points      INT         NOT NULL,
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_score_entry PRIMARY KEY (id),
    CONSTRAINT uq_score_source UNIQUE (source_type, source_id),
    CONSTRAINT chk_score_points CHECK (points > 0),
    CONSTRAINT chk_score_source_type CHECK (source_type IN ('SUBMISSION', 'QUIZ', 'IMPACT')),
    INDEX idx_score_pupil (pupil_id),
    INDEX idx_score_class (class_id)
);

-- ---------------------------------------------------------------------
--  Table: pupil_badge (badges earned by pupils)
--  A pupil gets a given badge only once.
-- ---------------------------------------------------------------------
CREATE TABLE pupil_badge (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    pupil_id   VARCHAR(64) NOT NULL,
    badge_id   BIGINT      NOT NULL,
    awarded_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_pupil_badge PRIMARY KEY (id),
    CONSTRAINT uq_pupil_badge UNIQUE (pupil_id, badge_id),
    CONSTRAINT fk_pupil_badge_badge FOREIGN KEY (badge_id) REFERENCES badge (id),
    INDEX idx_pupil_badge_pupil (pupil_id)
);

-- =====================================================================
--  Sample data
--  Pupils 1, 2, 3 are in class 1 ; pupils 4, 5 are in class 2.
--  Totals: pupil 1 = 100, pupil 2 = 160, pupil 3 = 30, pupil 4 = 320, pupil 5 = 60
--          class 1 = 290, class 2 = 380
--  The badges below match these totals (same result as the automatic award).
-- =====================================================================

INSERT INTO badge (code, name, description, required_points) VALUES
    ('ECO_STARTER',    'Eco Starter',      'Reach 50 points',                         50),
    ('ECO_FRIEND',     'Eco Friend',       'Reach 150 points',                       150),
    ('ECO_HERO',       'Eco Hero',         'Reach 300 points',                       300),
    ('TEACHER_CHOICE', 'Teacher''s Choice', 'Special badge given by a teacher',        0);

INSERT INTO score_entry (pupil_id, class_id, source_type, source_id, points, created_at) VALUES
    ('1', '1', 'QUIZ',       'quiz-result-1',  20, '2026-11-02 09:15:00'),
    ('1', '1', 'SUBMISSION', 'submission-1',   50, '2026-11-04 14:00:00'),
    ('1', '1', 'QUIZ',       'quiz-result-2',  30, '2026-11-10 10:30:00'),
    ('2', '1', 'SUBMISSION', 'submission-2',  120, '2026-11-05 11:00:00'),
    ('2', '1', 'QUIZ',       'quiz-result-3',  40, '2026-11-10 10:35:00'),
    ('3', '1', 'QUIZ',       'quiz-result-4',  30, '2026-11-10 10:40:00'),
    ('4', '2', 'SUBMISSION', 'submission-3',  200, '2026-11-06 15:20:00'),
    ('4', '2', 'SUBMISSION', 'submission-4',  120, '2026-11-12 16:00:00'),
    ('5', '2', 'QUIZ',       'quiz-result-5',  60, '2026-11-11 09:00:00');

INSERT INTO pupil_badge (pupil_id, badge_id, awarded_at) VALUES
    ('1', 1, '2026-11-04 14:00:00'),
    ('2', 1, '2026-11-05 11:00:00'),
    ('2', 2, '2026-11-10 10:35:00'),
    ('4', 1, '2026-11-06 15:20:00'),
    ('4', 2, '2026-11-06 15:20:00'),
    ('4', 3, '2026-11-12 16:00:00'),
    ('5', 1, '2026-11-11 09:00:00'),
    ('3', 4, '2026-11-13 08:30:00');
