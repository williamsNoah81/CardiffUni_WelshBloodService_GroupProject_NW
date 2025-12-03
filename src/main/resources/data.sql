insert into wbs_schema.hospitals (id, name, reference_code)
values (UUID(), 'Hospital 1', 'A5u8GB');

insert into wbs_schema.hospitals (id, name, reference_code)
values (uuid(), 'Hospital 2', 'AB255j');

insert into wbs_schema.hospitals (id, name, reference_code)
values (uuid(), 'Hospital 3', '55nfJ9');

INSERT INTO wbs_schema.hospitals (id, name) VALUES (UUID(), 'Integration test');

insert into wbs_schema.roles (id, name) values (3,  'HOSPITAL_ADMIN');

