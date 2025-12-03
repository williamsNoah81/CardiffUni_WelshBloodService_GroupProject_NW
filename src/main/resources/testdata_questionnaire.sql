-- ==========================================
-- 1. CLEAR EXISTING DATA (Optional, for clean state)
-- ==========================================
-- DELETE FROM answer_logs;
-- DELETE FROM reference_results;
-- DELETE FROM answers;
-- DELETE FROM questions;
-- DELETE FROM questionnaire;
-- DELETE FROM categories;
-- DELETE FROM outcomes;

-- ==========================================
-- 2. INSERT OUTCOMES
-- ==========================================
INSERT INTO outcomes (code, label, descriptions) VALUES
                                                     ('PENDING','Pending questionnaire','This questionnaire run has not been complete yet'),
                                                     ('END', 'End Process', 'The process is complete. No further action required.'),
                                                     ('RCI', 'Refer to RCI', 'Please refer this sample/case to the Reference Laboratory (RCI).'),
                                                     ('INFO_NEO', 'Neonate Info', 'ABO antigens are not fully developed on neonates, explaining dual population reactions. Re-testing at 6 months is advised.'),
                                                     ('INFO_BMT', 'BMT Info', 'BMT/SCT patients have strict transfusion protocol which must be followed.'),
                                                     ('ISSUE', 'Issue Unit', 'Crossmatch compatible. Unit is suitable for issue.');

-- ==========================================
-- 3. INSERT CATEGORIES
-- ==========================================
-- Using hardcoded UUIDs for reference in this script
SET @CAT_ABO = UUID();
SET @CAT_RH = UUID();
SET @CAT_ABID = UUID();
SET @CAT_AUTO = UUID();
SET @CAT_XM = UUID();

INSERT INTO categories (id, name) VALUES
                                      (@CAT_ABO, 'ABO'),
                                      (@CAT_RH, 'Rh'),
                                      (@CAT_ABID, 'Antibody ID'),
                                      (@CAT_AUTO, 'Autoantibody ID'),
                                      (@CAT_XM, 'Crossmatch');

-- ==========================================
-- 4. INSERT QUESTIONNAIRES
-- ==========================================
-- Common start statement for all
SET @STMT = 'Review the patients record for the following: Transfusion history, BMT history, Monoclonal Antibody therapies, Pregnancies';

SET @QN_ABO = UUID();
SET @QN_RH = UUID();
SET @QN_ABID = UUID();
SET @QN_AUTO = UUID();
SET @QN_XM = UUID();

INSERT INTO questionnaire (id, category_id, name, start_statement) VALUES
                                                                       (@QN_ABO, @CAT_ABO, 'ABO Discrepancy Check', @STMT),
                                                                       (@QN_RH, @CAT_RH, 'Rh Grouping Check', @STMT),
                                                                       (@QN_ABID, @CAT_ABID, 'Antibody Identification', @STMT),
                                                                       (@QN_AUTO, @CAT_AUTO, 'Autoantibody Investigation', @STMT),
                                                                       (@QN_XM, @CAT_XM, 'Crossmatch Resolution', @STMT);

-- ==========================================
-- 5. ABO QUESTIONS & ANSWERS
-- ==========================================

-- Q1
SET @Q_ABO_1 = UUID();
INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_ABO_1, @QN_ABO, 'Do you have a valid ABO?', 'Information option: Valid ABO group – no dual population reactions, accepted control result, reverse group reactions as expected.', 1);

-- Q2
SET @Q_ABO_2 = UUID();
INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_ABO_2, @QN_ABO, 'Has patient been transfused in last 3 months?', NULL, 2);

-- Q3
SET @Q_ABO_3 = UUID();
INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_ABO_3, @QN_ABO, 'Is the patient > 6 months old?', NULL, 3);

-- Q4
SET @Q_ABO_4 = UUID();
INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_ABO_4, @QN_ABO, 'Was the patient transfused identical ABO type? (e.g. group A to a group A)', NULL, 4);

-- Q5
SET @Q_ABO_5 = UUID();
INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_ABO_5, @QN_ABO, 'Has the patient received a Bone Marrow Transplant / Stem Cell Transplant?', NULL, 5);

-- Q6
SET @Q_ABO_6 = UUID();
INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_ABO_6, @QN_ABO, 'Is the dual population supported by the transfusion information?', NULL, 6);

-- Q7
SET @Q_ABO_7 = UUID();
INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_ABO_7, @QN_ABO, 'Is the dual population supported by BMT/ SCT information?', NULL, 7);

-- ANSWERS FOR ABO --

-- Q1 Answers
INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABO_1, 'Yes', NULL, 'END'),
                                                                                         (UUID(), @Q_ABO_1, 'No', @Q_ABO_2, NULL);

-- Q2 Answers
INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABO_2, 'Yes', @Q_ABO_4, NULL),
                                                                                         (UUID(), @Q_ABO_2, 'No', @Q_ABO_3, NULL);

-- Q3 Answers
INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABO_3, 'Yes', @Q_ABO_4, NULL),
                                                                                         (UUID(), @Q_ABO_3, 'No', NULL, 'INFO_NEO'); -- Outcome with Neonate Info

-- Q4 Answers
INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABO_4, 'Yes', @Q_ABO_5, NULL),
                                                                                         (UUID(), @Q_ABO_4, 'No', @Q_ABO_6, NULL);

-- Q5 Answers
INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABO_5, 'Yes', @Q_ABO_7, NULL),
                                                                                         (UUID(), @Q_ABO_5, 'No', NULL, 'RCI');

-- Q6 Answers
INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABO_6, 'Yes', NULL, 'END'),
                                                                                         (UUID(), @Q_ABO_6, 'No', NULL, 'RCI');

-- Q7 Answers
INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABO_7, 'Yes', NULL, 'INFO_BMT'), -- Outcome with BMT Info
                                                                                         (UUID(), @Q_ABO_7, 'No', NULL, 'RCI');


-- ==========================================
-- 6. Rh CATEGORY (Generated Questions)
-- ==========================================
SET @Q_RH_1 = UUID();
SET @Q_RH_2 = UUID();

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            (@Q_RH_1, @QN_RH, 'Does the RhD grouping match historical records?', 'Check previous LIMS records for D-type.', 1),
                                                                                            (@Q_RH_2, @QN_RH, 'Is the patient showing a weak D reaction?', NULL, 2);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_RH_1, 'Yes', NULL, 'END'),
                                                                                         (UUID(), @Q_RH_1, 'No', @Q_RH_2, NULL),
                                                                                         (UUID(), @Q_RH_2, 'Yes', NULL, 'RCI'),
                                                                                         (UUID(), @Q_RH_2, 'No', NULL, 'RCI');

-- ==========================================
-- 7. ANTIBODY ID CATEGORY (Generated Questions)
-- ==========================================
SET @Q_ABID_1 = UUID();
SET @Q_ABID_2 = UUID();

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            (@Q_ABID_1, @QN_ABID, 'Is the antibody screen positive?', 'Ensure controls are valid.', 1),
                                                                                            (@Q_ABID_2, @QN_ABID, 'Can the antibody be identified using the standard panel?', NULL, 2);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_ABID_1, 'Yes', @Q_ABID_2, NULL),
                                                                                         (UUID(), @Q_ABID_1, 'No', NULL, 'END'),
                                                                                         (UUID(), @Q_ABID_2, 'Yes', NULL, 'END'),
                                                                                         (UUID(), @Q_ABID_2, 'No', NULL, 'RCI');

-- ==========================================
-- 8. AUTOANTIBODY ID CATEGORY (Generated Questions)
-- ==========================================
SET @Q_AUTO_1 = UUID();

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
    (@Q_AUTO_1, @QN_AUTO, 'Is the Direct Antiglobulin Test (DAT) positive?', 'Check for auto-agglutination.', 1);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_AUTO_1, 'Yes', NULL, 'RCI'),
                                                                                         (UUID(), @Q_AUTO_1, 'No', NULL, 'END');

-- ==========================================
-- 9. CROSSMATCH CATEGORY (Generated Questions)
-- ==========================================
SET @Q_XM_1 = UUID();
SET @Q_XM_2 = UUID();

INSERT INTO questions (id, questionnaire_id, question, additional_info, question_order) VALUES
                                                                                            (@Q_XM_1, @QN_XM, 'Is the crossmatch compatible at IAT phase?', NULL, 1),
                                                                                            (@Q_XM_2, @QN_XM, 'Does the patient have a history of clinically significant antibodies?', NULL, 2);

INSERT INTO answers (id, question_id, answers_text, next_questions_id, outcome_code) VALUES
                                                                                         (UUID(), @Q_XM_1, 'Yes', @Q_XM_2, NULL),
                                                                                         (UUID(), @Q_XM_1, 'No', NULL, 'RCI'),
                                                                                         (UUID(), @Q_XM_2, 'Yes', NULL, 'RCI'), -- Refer complex history to RCI
                                                                                         (UUID(), @Q_XM_2, 'No', NULL, 'ISSUE');  -- Safe to issue