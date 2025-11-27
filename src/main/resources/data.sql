use wbs_schema;
insert into hospitals (id, name, reference_code)
values (UUID(), 'Hospital 1', 'A5u8GB');

insert into hospitals (id, name, reference_code)
values (uuid(), 'Hospital 2', 'AB255j');

insert into hospitals (id, name, reference_code)
values (uuid(), 'Hospital 3', '55nfJ9');

INSERT INTO categories (id, name) VALUES (UUID(), 'Integration test');