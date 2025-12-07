create database if not exists wbs_schema;
use wbs_schema;

create table if not exists roles (
                                     id int PRIMARY KEY,
                                     name VARCHAR(50) NOT NULL
);

create table if not exists hospitals (
                                         id UUID PRIMARY KEY,
                                         name varchar(150) NOT NULL,
                                         reference_code VARCHAR(50) NOT NULL UNIQUE
);

create table if not exists users (
                                     id UUID PRIMARY KEY,
                                     first_name VARCHAR(150) NOT NULL,
                                     last_name VARCHAR(150) NOT NULL,
                                     email varchar(150) NOT NULL UNIQUE,
                                     reference_code VARCHAR(50),
                                     password VARCHAR(255) NOT NULL,
                                     role_id int NOT NULL,

                                     constraint fk_users_role
                                         foreign key (role_id) references roles(id),

                                     constraint fk_users_hospital_ref
                                         foreign key (reference_code) references hospitals(reference_code)
);

create table if not exists categories (
                                          id UUID PRIMARY KEY,
                                          name varchar(150) NOT NULL
);

create table if not exists questionnaire (
                                             id UUID PRIMARY KEY,
                                             category_id UUID NOT NULL,
                                             name varchar(150) NOT NULL,
                                             start_statement TEXT,
                                             last_updated DATETIME,

                                             constraint fk_categoryId
                                                 foreign key (category_id) references categories(id)
);

create table if not exists questions (
                                         id UUID PRIMARY KEY,
                                         question text NOT NULL,
                                         questionnaire_id UUID NOT NULL,
                                         additional_info TEXT,
                                         question_order INT,

                                         constraint fk_question_quiz
                                             foreign key (questionnaire_id) references questionnaire(id)
                                                 on delete cascade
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

                                       constraint fk_answers_questions
                                           foreign key (question_id) references questions(id)
                                               on delete cascade,

                                       constraint fk_answers_next_question
                                           foreign key (next_questions_id) references questions(id)
                                               on delete set null,

                                       constraint fk_answers_outcome
                                           foreign key (outcome_code) references outcomes(code)
);

create table if not exists reference_results (
                                                 id UUID primary key,
                                                 reference_code VARCHAR(50) NOT NULL,
                                                 questionnaire_id UUID NOT NULL,
                                                 test_type VARCHAR(50) NOT NULL,
                                                 outcome_code VARCHAR(50) NULL,
                                                 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                                 constraint fk_refresults_hospital
                                                     foreign key (reference_code) references hospitals(reference_code),

                                                 constraint fk_refresults_questionnaire
                                                     foreign key (questionnaire_id) references questionnaire(id)
                                                         on delete cascade,

                                                 constraint fk_refresults_outcome
                                                     foreign key (outcome_code) references outcomes(code)
);

create table if not exists answer_logs (
                                           id UUID primary key,
                                           reference_result_id UUID NOT NULL,
                                           question_id UUID NOT NULL,
                                           answer_id UUID NOT NULL,
                                           timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                           constraint fk_answerlogs_ref
                                               foreign key (reference_result_id) references reference_results(id)
                                                   on delete cascade,

                                           constraint fk_answerlogs_question
                                               foreign key (question_id) references questions(id)
                                                   on delete cascade,

                                           constraint fk_answerlogs_answer
                                               foreign key (answer_id) references answers(id)
                                                   on delete cascade
);
 