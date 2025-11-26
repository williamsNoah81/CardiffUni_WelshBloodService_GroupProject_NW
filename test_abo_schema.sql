/* this database is used for the situation without login page. (based on cameron's)
 * It means, I can use this sql once I start test the page.
 * just need to adjust the TestController and remove the session part, directly get everything from database.
 * I didn't finish the result page so for this sql, the value goes to that page is null.
 */

CREATE DATABASE IF NOT EXISTS abo_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE abo_test;

DROP TABLE IF EXISTS answer_logs;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS questionnaire;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    is_patient BOOLEAN NOT NULL DEFAULT TRUE,
    current_question_id BIGINT NULL
);

INSERT INTO users (username, password, is_patient, current_question_id)
VALUES ('testuser', 'test123', TRUE, NULL);

CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL
);

INSERT INTO categories (name) VALUES ('ABO');

CREATE TABLE questionnaire (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    CONSTRAINT fk_questionnaire_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
);

INSERT INTO questionnaire (category_id, name)
VALUES (1, 'ABO decision tree example');

CREATE TABLE questions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    questionnaire_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    CONSTRAINT fk_questions_questionnaire
        FOREIGN KEY (questionnaire_id) REFERENCES questionnaire(id)
);

INSERT INTO questions (questionnaire_id, question_text) VALUES
(1, 'Q1. Do you have a valid ABO? (Valid ABO group – no dual population, control result OK, reverse group as expected.)');

INSERT INTO questions (questionnaire_id, question_text) VALUES
(1, 'Q2. Has patient been transfused in last 3 months?');

INSERT INTO questions (questionnaire_id, question_text) VALUES
(1, 'Q3. Is the patient > 6 months old?');

INSERT INTO questions (questionnaire_id, question_text) VALUES
(1, 'Q4. Was the patient transfused identical ABO type? (e.g. group A to group A)');

INSERT INTO questions (questionnaire_id, question_text) VALUES
(1, 'Q5. Has the patient received a Bone Marrow Transplant / Stem Cell Transplant?');

INSERT INTO questions (questionnaire_id, question_text) VALUES
(1, 'Q6. Is the dual population supported by the transfusion information?');

INSERT INTO questions (questionnaire_id, question_text) VALUES
(1, 'Q7. Is the dual population supported by BMT / SCT information?');

CREATE TABLE answers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    answer_text VARCHAR(255) NOT NULL,
    next_question_id BIGINT NULL,
    CONSTRAINT fk_answers_question
        FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT fk_answers_next_question
        FOREIGN KEY (next_question_id) REFERENCES questions(id)
);

INSERT INTO answers (question_id, answer_text, next_question_id) VALUES
(1, 'Yes (valid ABO, no further action needed)', NULL),
(1, 'No (ABO not valid, continue investigation)', 2);

INSERT INTO answers (question_id, answer_text, next_question_id) VALUES
(2, 'Yes (transfused in last 3 months)', 4),
(2, 'No (no transfusion in last 3 months)', 3);

INSERT INTO answers (question_id, answer_text, next_question_id) VALUES
(3, 'Yes (> 6 months old)', 4),
(3, 'No (≤ 6 months, consider neonatal guidance)', NULL);

INSERT INTO answers (question_id, answer_text, next_question_id) VALUES
(4, 'Yes (identical ABO transfusion)', 5),
(4, 'No (different ABO transfusion)', 6);

INSERT INTO answers (question_id, answer_text, next_question_id) VALUES
(5, 'Yes (BMT / SCT received)', 7),
(5, 'No (no BMT / SCT, refer to RCI)', NULL);

INSERT INTO answers (question_id, answer_text, next_question_id) VALUES
(6, 'Yes (supported by transfusion info)', NULL),
(6, 'No (not supported, refer to RCI)', NULL);

INSERT INTO answers (question_id, answer_text, next_question_id) VALUES
(7, 'Yes (supported by BMT / SCT info)', NULL),
(7, 'No (not supported, refer to RCI)', NULL);

CREATE TABLE answer_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    answer_id BIGINT NOT NULL,
    answered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_answerlogs_user
        FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_answerlogs_question
        FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT fk_answerlogs_answer
        FOREIGN KEY (answer_id) REFERENCES answers(id)
);

UPDATE users SET current_question_id = 1 WHERE username = 'testuser';
