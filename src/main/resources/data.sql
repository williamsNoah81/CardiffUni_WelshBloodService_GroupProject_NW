DELETE FROM users;
DELETE FROM roles;
DELETE FROM hospitals;


INSERT INTO roles (id, name)
VALUES ('11111111-1111-1111-1111-111111111111', 'LAB_WORKER');

INSERT INTO roles (id, name)
VALUES ('22222222-2222-2222-2222-222222222222', 'HOSPITAL_USER');

INSERT INTO hospitals (id, name, email, reference_code)
VALUES ('33333333-3333-3333-3333-333333333333', 'University Hospital', 'admin@wales.nhs', 'HEATH01');