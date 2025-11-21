drop database if exists wbs_schema;
create database if not exists wbs_schema;
use wbs_schema;

create table if not exists roles (
     id UUID PRIMARY KEY,
     name VARCHAR(50) NOT NULL
);

create table if not exists hospitals (
     id UUID PRIMARY KEY,
     name varchar(150) NOT NULL,
     email varchar(150) NOT NULL UNIQUE,
     reference_code VARCHAR(50) NOT NULL UNIQUE
);

create table if not exists users (
     id UUID PRIMARY KEY,
     first_name VARCHAR(150) NOT NULL,
     last_name VARCHAR(150) NOT NULL,
     email varchar(150) NOT NULL UNIQUE,
     reference_code VARCHAR(50),
     password VARCHAR(255) NOT NULL,
     role_id UUID NOT NULL,

     constraint fk_users_role
         FOREIGN KEY (role_id) REFERENCES roles(id) ,

     constraint fk_users_hospital_ref
         foreign key (reference_code) references hospitals(reference_code)
);

create table if not exists questionnaire (
     id UUID PRIMARY KEY,
     name varchar(150) NOT NULL
);

create table if not exists questions (
     id UUID PRIMARY KEY,
     question text NOT NULL,
     questionnaire_id UUID NOT NULL,
     constraint fk_question_quiz
     foreign key (questionnaire_id) references questionnaire(id)
);

create table if not exists outcomes (
    code varchar(50) primary key,
    label varchar(50) not null,
    descriptions TEXT
);

create table if not exists answers (
    id UUID PRIMARY KEY,
    question_id UUID NOT NULL,
    answers_text VARCHAR(255) NOT NULL,
    next_questions_id UUID default null,
    outcome_code VARCHAR(50) default null,
    weight integer DEFAULT 0,
    flag_code VARCHAR(100),

    constraint fk_answers_questions
    foreign key (question_id) references questions(id),

    constraint fk_answers_next_question
    foreign key (next_questions_id) references questions(id),

    constraint fk_answers_outcome
    foreign key (outcome_code) references outcomes(code)
);

create table if not exists flags (
    flag_code VARCHAR(100) primary key,
    description TEXT NOT NULL,
    override_outcome VARCHAR(50),

    CONSTRAINT fk_flags_outcome
    foreign key (override_outcome) references outcomes(code)
);

create table if not exists scoring_rules (
    id UUID PRIMARY KEY,
    min_score integer not null,
    max_score integer not null,
    outcome VARCHAR(50) not null,

    constraint fk_scoring_rules_outcome
    foreign key (outcome) references outcomes(code)
);

create table if not exists reference_results (
     id UUID primary key,
     reference_code VARCHAR(50) NOT NULL,
     questionnaire_id UUID NOT NULL,
     outcome_code VARCHAR(50) NOT NULL,
     total_score integer default 0,
     created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

     constraint fk_refresults_hospital
         foreign key (reference_code) references hospitals(reference_code),

     constraint fk_refresults_questionnaire
         foreign key (questionnaire_id) references questionnaire(id),

     constraint fk_refresults_outcome
         foreign key (outcome_code) references outcomes(code)
);

create table answer_logs (
     id UUID primary key,
     reference_result_id UUID NOT NULL,
     question_id UUID NOT NULL,
     answer_id UUID NOT NULL,
     timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

     constraint fk_answerlogs_ref
         foreign key (reference_result_id) references reference_results(id),

     constraint fk_answerlogs_question
         foreign key (question_id) references questions(id),

     constraint fk_answerlogs_answer
         foreign key (answer_id) references answers(id)
);

