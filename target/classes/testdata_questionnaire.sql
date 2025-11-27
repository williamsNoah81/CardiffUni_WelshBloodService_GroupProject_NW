INSERT INTO questionnaires (id, name) VALUES
    ('00000000-0000-0000-0000-00000000ab01', 'ABO Test Questionnaire');

INSERT INTO outcomes (code, label, descriptions) VALUES
     ('ABO_NORMAL', 'Normal Result', 'Everything looks fine according to your answers.'),
     ('ABO_ALERT',  'Alert Needed',  'Some answers suggest that further medical consultation is recommended.');

INSERT INTO questions (id, questionnaire_id, question, image_path, display_order) VALUES
      ('00000000-0000-0000-0000-000000000001',
       '00000000-0000-0000-0000-00000000ab01',
       'Is the patient conscious?',
       NULL,
       1),
      ('00000000-0000-0000-0000-000000000002',
       '00000000-0000-0000-0000-00000000ab01',
       'Is the patient breathing normally?',
       NULL,
       2);

INSERT INTO answers (id, question_id, answers_text, next_question_id, outcome_code) VALUES
    ('00000000-0000-0000-0000-000000000101',
     '00000000-0000-0000-0000-000000000001',
     'Yes',
     NULL,
     'ABO_NORMAL'),
    ('00000000-0000-0000-0000-000000000102',
     '00000000-0000-0000-0000-000000000001',
     'No',
     '00000000-0000-0000-0000-000000000002',
     NULL);

INSERT INTO answers (id, question_id, answers_text, next_question_id, outcome_code) VALUES
    ('00000000-0000-0000-0000-000000000201',
     '00000000-0000-0000-0000-000000000002',
     'Yes',
     NULL,
     'ABO_NORMAL'),
    ('00000000-0000-0000-0000-000000000202',
     '00000000-0000-0000-0000-000000000002',
     'No',
     NULL,
     'ABO_ALERT');