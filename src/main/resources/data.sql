INSERT INTO roles (id, name) VALUES (1, 'LAB_WORKER');
INSERT INTO roles (id, name) VALUES (2, 'HOSPITAL_USER');
INSERT INTO roles (id, name) VALUES (3, 'HOSPITAL_ADMIN');

insert into hospitals (id, name, reference_code)
values (UUID(), 'Hospital 1', 'A5u8GB');

insert into hospitals (id, name, reference_code)
values (uuid(), 'Hospital 2', 'AB255j');

insert into hospitals (id, name, reference_code)
values (uuid(), 'Hospital 3', '55nfJ9');
