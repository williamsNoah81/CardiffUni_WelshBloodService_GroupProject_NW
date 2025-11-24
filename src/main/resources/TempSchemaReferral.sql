drop table if exists hospitals;
create table if not exists hospitals (
    id int PRIMARY KEY auto_increment,
    name varchar(150) NOT NULL,
    reference_code VARCHAR(50) UNIQUE
);

insert into hospitals (name) VALUES ('Hospital A');
insert into hospitals (name) VALUES ('Hospital B');