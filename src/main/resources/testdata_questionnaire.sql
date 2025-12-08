-- ==========================================
-- 1. CLEAR EXISTING DATA (Optional, for clean state)
-- ==========================================
-- DELETE FROM answer_logs；
-- DELETE FROM reference_results;
-- DELETE FROM answers;
-- DELETE FROM questions;
-- DELETE FROM questionnaire;
-- DELETE FROM categories;
-- DELETE FROM outcomes;
-- SHOW CREATE TABLE users;
-- UPDATE users
-- SET password = '$2a$10$A1Yo5M9VrsNDxvB496Xb5O9zLOk5now3Mt6uFZFPzuMZarHfdV2xa'
-- WHERE email = 'bob@stmarys.com';
-- ==========================================
-- 2. INSERT OUTCOMES
-- ==========================================
INSERT INTO outcomes (code, label, descriptions) VALUES
                                                     ('END', 'Process Complete', 'The process has ended successfully.'),
                                                     ('RCI', 'Refer to RCI', 'Please refer to the Reference Centre for Investigations.'),
                                                     ('PENDING', 'Pending', 'Questionnaire is not yet completed');

INSERT INTO categories (id, name) VALUES
                                      ('11111111-1111-1111-1111-111111111111', 'ABO'),
                                      ('22222222-2222-2222-2222-222222222222', 'Rh'),
                                      ('33333333-3333-3333-3333-333333333333', 'Antibody ID'),
                                      ('44444444-4444-4444-4444-444444444444', 'Autoantibody ID'),
                                      ('55555555-5555-5555-5555-555555555555', 'Crossmatch');

INSERT INTO questionnaire (id, category_id, name, start_statement, last_updated) VALUES
    ('aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111', 'ABO Check',
     'Review the patients record for the following:
     Transfusion history
     BMT history
     Monoclonal Antibody therapies
     Pregnancies', CURRENT_TIMESTAMP);

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            ('11111111-1111-1111-1111-000000000001', 'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Do you have a valid ABO?', 'Information option: Valid ABO group – no dual population reactions, accepted control result, reverse group reactions as expected.', 1),
                                                                                            ('11111111-1111-1111-1111-000000000002', 'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Has patient been transfused in last 3 months?', NULL, 2),
                                                                                            ('11111111-1111-1111-1111-000000000003', 'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Is the patient > 6 months old?', NULL, 3),
                                                                                            ('11111111-1111-1111-1111-000000000004', 'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Was the patient transfused identical ABO type? E.g. group A to a group A', NULL, 4),
                                                                                            ('11111111-1111-1111-1111-000000000005', 'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Has the patient received a Bone Marrow Transplant/ Stem Cell Transplant?', NULL, 5),
                                                                                            ('11111111-1111-1111-1111-000000000006', 'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Is the dual population supported by the transfusion information?', NULL, 6),
                                                                                            ('11111111-1111-1111-1111-000000000007', 'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Is the dual population supported by BMT/ SCT information?', NULL, 7);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000001', 'Yes', NULL, 'END'),
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000001', 'No', '11111111-1111-1111-1111-000000000002', NULL),

                                                                                         (UUID(), '11111111-1111-1111-1111-000000000002', 'Yes', '11111111-1111-1111-1111-000000000004', NULL),
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000002', 'No', '11111111-1111-1111-1111-000000000003', NULL),

                                                                                         (UUID(), '11111111-1111-1111-1111-000000000003', 'Yes', '11111111-1111-1111-1111-000000000004', NULL),
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000003', 'No', NULL, 'END'),

                                                                                         (UUID(), '11111111-1111-1111-1111-000000000004', 'Yes', '11111111-1111-1111-1111-000000000005', NULL),
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000004', 'No', '11111111-1111-1111-1111-000000000006', NULL),

                                                                                         (UUID(), '11111111-1111-1111-1111-000000000005', 'Yes', '11111111-1111-1111-1111-000000000007', NULL),
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000005', 'No', NULL, 'RCI'),

                                                                                         (UUID(), '11111111-1111-1111-1111-000000000006', 'Yes', NULL, 'END'),
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000006', 'No', NULL, 'RCI'),

                                                                                         (UUID(), '11111111-1111-1111-1111-000000000007', 'Yes', NULL, 'END'),
                                                                                         (UUID(), '11111111-1111-1111-1111-000000000007', 'No', NULL, 'RCI');

INSERT INTO questionnaire (id, category_id, name, start_statement, last_updated) VALUES
    ('bbbb2222-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '22222222-2222-2222-2222-222222222222', 'Rh Grouping',
     'Review the patients record for the following:
     Transfusion history
     BMT history
     Monoclonal Antibody therapies
     Pregnancies', CURRENT_TIMESTAMP);

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            ('22222222-2222-2222-2222-000000000001', 'bbbb2222-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'Are the Rh(D) control results negative?', 'Controls must be negative to validate the Rh type.', 1),
                                                                                            ('22222222-2222-2222-2222-000000000002', 'bbbb2222-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'Is there a discrepancy between current and historical Rh type?', NULL, 2),
                                                                                            ('22222222-2222-2222-2222-000000000003', 'bbbb2222-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'Does the patient have a history of Anti-D?', NULL, 3);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), '22222222-2222-2222-2222-000000000001', 'Yes', '22222222-2222-2222-2222-000000000002', NULL),
                                                                                         (UUID(), '22222222-2222-2222-2222-000000000001', 'No', NULL, 'RCI'),

                                                                                         (UUID(), '22222222-2222-2222-2222-000000000002', 'Yes', NULL, 'RCI'),
                                                                                         (UUID(), '22222222-2222-2222-2222-000000000002', 'No', '22222222-2222-2222-2222-000000000003', NULL),

                                                                                         (UUID(), '22222222-2222-2222-2222-000000000003', 'Yes', NULL, 'RCI'),
                                                                                         (UUID(), '22222222-2222-2222-2222-000000000003', 'No', NULL, 'END');

INSERT INTO questionnaire (id, category_id, name, start_statement, last_updated) VALUES
    ('cccc3333-cccc-cccc-cccc-cccccccccccc', '33333333-3333-3333-3333-333333333333', 'Antibody Identification',
     'Review the patients record for the following:
     Transfusion history
     BMT history
     Monoclonal Antibody therapies
     Pregnancies', CURRENT_TIMESTAMP);

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            ('33333333-3333-3333-3333-000000000001', 'cccc3333-cccc-cccc-cccc-cccccccccccc', 'Is the Antibody Screen Positive?', NULL, 1),
                                                                                            ('33333333-3333-3333-3333-000000000002', 'cccc3333-cccc-cccc-cccc-cccccccccccc', 'Does the panel suggest a single alloantibody?', 'Check for clear specificity patterns.', 2),
                                                                                            ('33333333-3333-3333-3333-000000000003', 'cccc3333-cccc-cccc-cccc-cccccccccccc', 'Is the Autocontrol Negative?', NULL, 3);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), '33333333-3333-3333-3333-000000000001', 'Yes', '33333333-3333-3333-3333-000000000002', NULL),
                                                                                         (UUID(), '33333333-3333-3333-3333-000000000001', 'No', NULL, 'END'),

                                                                                         (UUID(), '33333333-3333-3333-3333-000000000002', 'Yes', '33333333-3333-3333-3333-000000000003', NULL),
                                                                                         (UUID(), '33333333-3333-3333-3333-000000000002', 'No', NULL, 'RCI'),

                                                                                         (UUID(), '33333333-3333-3333-3333-000000000003', 'Yes', NULL, 'END'),
                                                                                         (UUID(), '33333333-3333-3333-3333-000000000003', 'No', NULL, 'RCI');

INSERT INTO questionnaire (id, category_id, name, start_statement, last_updated) VALUES
    ('dddd4444-dddd-dddd-dddd-dddddddddddd', '44444444-4444-4444-4444-444444444444', 'Autoantibody Check',
     'Review the patients record for the following:
     Transfusion history
     BMT history
     Monoclonal Antibody therapies
     Pregnancies', CURRENT_TIMESTAMP);

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            ('44444444-4444-4444-4444-000000000001', 'dddd4444-dddd-dddd-dddd-dddddddddddd', 'Is the Direct Antiglobulin Test (DAT) Positive?', NULL, 1),
                                                                                            ('44444444-4444-4444-4444-000000000002', 'dddd4444-dddd-dddd-dddd-dddddddddddd', 'Has the patient been transfused in the last 3 months?', 'Recent transfusion may indicate alloantibodies masking as auto.', 2);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), '44444444-4444-4444-4444-000000000001', 'Yes', '44444444-4444-4444-4444-000000000002', NULL),
                                                                                         (UUID(), '44444444-4444-4444-4444-000000000001', 'No', NULL, 'END'),

                                                                                         (UUID(), '44444444-4444-4444-4444-000000000002', 'Yes', NULL, 'RCI'),
                                                                                         (UUID(), '44444444-4444-4444-4444-000000000002', 'No', NULL, 'END');

INSERT INTO questionnaire (id, category_id, name, start_statement, last_updated) VALUES
    ('eeee5555-eeee-eeee-eeee-eeeeeeeeeeee', '55555555-5555-5555-5555-555555555555', 'Crossmatch',
     'Review the patients record for the following:
     Transfusion history
     BMT history
     Monoclonal Antibody therapies
     Pregnancies', CURRENT_TIMESTAMP);

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            ('55555555-5555-5555-5555-000000000001', 'eeee5555-eeee-eeee-eeee-eeeeeeeeeeee', 'Are the donor and recipient ABO compatible?', NULL, 1),
                                                                                            ('55555555-5555-5555-5555-000000000002', 'eeee5555-eeee-eeee-eeee-eeeeeeeeeeee', 'Is the IAT Crossmatch compatible?', 'Look for agglutination or hemolysis.', 2);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), '55555555-5555-5555-5555-000000000001', 'Yes', '55555555-5555-5555-5555-000000000002', NULL),
                                                                                         (UUID(), '55555555-5555-5555-5555-000000000001', 'No', NULL, 'RCI'),

                                                                                         (UUID(), '55555555-5555-5555-5555-000000000002', 'Yes', NULL, 'END'),
                                                                                         (UUID(), '55555555-5555-5555-5555-000000000002', 'No', NULL, 'RCI');




INSERT INTO roles (id, name) VALUES
                                 (1, 'LAB_WORKER'),
                                 (2, 'HOSPITAL_USER'),
                                 (3, 'HOSPITAL_ADMIN')
ON DUPLICATE KEY UPDATE name = name;

INSERT INTO hospitals (id, name, reference_code) VALUES
                                                     (UUID(), 'St. Mary''s Hospital', 'STM001'),
                                                     (UUID(), 'General Cross Hospital', 'GEN002'),
                                                     (UUID(), 'Royal Infirmary', 'ROY003');

INSERT INTO users (id, first_name, last_name, email, reference_code, password, role_id) VALUES
                                                                                            (UUID(), 'Alice', 'Admin', 'admin@stmarys.com', 'STM001', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 3),
                                                                                            (UUID(), 'Bob', 'User', 'bob@stmarys.com', 'STM001', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 2),
                                                                                            (UUID(), 'Carol', 'User', 'carol@gencross.com', 'GEN002', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 2),
                                                                                            (UUID(), 'David', 'Lab', 'david@labservices.com', 'ROY003', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 1);

-- Example 1: Bob completed an ABO check successfully (END)
INSERT INTO reference_results (id, reference_code, questionnaire_id, isEducational, outcome_code, created_at)
VALUES (
           UUID(),
           'STM001',
           'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
           0,               -- not educational
           'END',
           NOW() - INTERVAL 2 DAY
       );

-- Example 2: Carol did a check that required referral (RCI)
INSERT INTO reference_results (id, reference_code, questionnaire_id, isEducational, outcome_code, created_at)
VALUES (
           UUID(),
           'GEN002',
           'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
           0,
           'RCI',
           NOW() - INTERVAL 5 HOUR
       );

-- Example 3: Alice (Admin) ran an educational check
INSERT INTO reference_results (id, reference_code, questionnaire_id, isEducational, outcome_code, created_at)
VALUES (
           UUID(),
           'STM001',
           'aaaa1111-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
           1,               -- educational
           'END',
           NOW()
       );
