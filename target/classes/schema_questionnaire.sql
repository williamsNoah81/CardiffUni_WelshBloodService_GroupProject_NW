DROP TABLE IF EXISTS answer_logs;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS outcomes;
DROP TABLE IF EXISTS questionnaires;

CREATE TABLE questionnaires (
    id CHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE outcomes (
    code VARCHAR(50) PRIMARY KEY,
    label VARCHAR(255) NOT NULL,
    descriptions TEXT
);

CREATE TABLE questions (
    id CHAR(36) PRIMARY KEY,
    questionnaire_id CHAR(36) NOT NULL,
    question TEXT NOT NULL,
    image_path VARCHAR(255),
    display_order INT NOT NULL,
    CONSTRAINT fk_questions_questionnaire
        FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id)
);

CREATE TABLE answers (
    id CHAR(36) PRIMARY KEY,
    question_id CHAR(36) NOT NULL,
    answers_text VARCHAR(255) NOT NULL,
    next_question_id CHAR(36),
    outcome_code VARCHAR(50),
    CONSTRAINT fk_answers_question
        FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT fk_answers_next_question
        FOREIGN KEY (next_question_id) REFERENCES questions(id),
    CONSTRAINT fk_answers_outcome
        FOREIGN KEY (outcome_code) REFERENCES outcomes(code)
);

CREATE TABLE answer_logs (
    id CHAR(36) PRIMARY KEY,
    session_key VARCHAR(100) NOT NULL,
    questionnaire_id CHAR(36) NOT NULL,
    question_id CHAR(36) NOT NULL,
    answer_id CHAR(36) NOT NULL,
    answered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_logs_questionnaire
        FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id),
    CONSTRAINT fk_logs_question
        FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT fk_logs_answer
        FOREIGN KEY (answer_id) REFERENCES answers(id)
);
