ALTER USER 'root'@'localhost' IDENTIFIED VIA mysql_native_password USING PASSWORD('comsc');
FLUSH PRIVILEGES;
INSERT INTO outcomes (code, label, descriptions) VALUES
                                                     ('END', 'Process Complete', 'The process has ended successfully.'),
                                                     ('RCI', 'Refer to RCI', 'Please refer to the Reference Centre for Investigations.'),
                                                     ('PENDING', 'Pending', 'Questionnaire is not yet completed');

INSERT INTO hospitals (id, name, reference_code) VALUES
                                                     (UUID(), 'Hospital 1', 'STM001'),
                                                     (UUID(), 'Hospital 2', 'GEN002'),
                                                     (UUID(), 'Hospital 3', 'ROY003');

INSERT INTO roles (id, name) VALUES
                                 (1, 'LAB_WORKER'),
                                 (2, 'HOSPITAL_USER'),
                                 (3, 'HOSPITAL_ADMIN');

INSERT INTO users (id, first_name, last_name, email, reference_code, password, role_id) VALUES
                                                                                            (UUID(), 'user', '1', 'user1@stmarys.com', 'STM001', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 3),
                                                                                            (UUID(), 'user', '2', 'user2@stmarys.com', 'STM001', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 2),
                                                                                            (UUID(), 'user', '3', 'user3@gencross.com', 'GEN002', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 2),
                                                                                            (UUID(), 'user', '4', 'user4@labservices.com', 'ROY003', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 1),
                                                                                            (UUID(), 'user', '5', 'xyz@xyz.com', 'STM001', '$2a$10$Nc2Hr828Kk2SE4U3KKflguSaJMrQouU9sa2T0JqCo.e4lvJS/0nxC', 3),
                                                                                            (UUID(), 'user', '6', 'abc@abc.com', null, '$2a$10$Nc2Hr828Kk2SE4U3KKflguSaJMrQouU9sa2T0JqCo.e4lvJS/0nxC', 1);;