-- Job 141557 of 1620049 > |█▋                  |8.74%
-- Process finished with exit code 130 (I ended it)
-- Need to quash Coordinates, Locations, Experiences
-- Profiles, Salaries. All of these tables have a 1:1 reference
-- to the inputted job descriptions, this is not their intended purpose
create table if not exists work_types (
   id serial primary key,
   data varchar(255) unique not null
);
create table if not exists post_preferences (
    id serial primary key,
    data varchar(255) unique not null
);
create table if not exists qualifications (
    id serial primary key,
    data varchar(255) unique not null
);
create table if not exists countries (
    id serial primary key,
    data varchar(255) unique not null
);
create table if not exists cities (
    id serial primary key,
    data varchar(255) unique not null
);
create table if not exists sectors (
    id serial primary key,
    data varchar(255) unique not null
);
create table if not exists industries (
    id serial primary key,
    data varchar(255) unique not null
);
create table if not exists portals (
    id serial primary key,
    data varchar(255) unique not null
);
-- create table if not exists roles (
--     id serial primary key,
--     data varchar(255) unique not null
--
-- );
create table if not exists titles (
    id serial primary key,
    data varchar(255) unique not null
);
create table if not exists salaries (
    id serial primary key,
    currency character,
    minimum int not null,
    maximum int not null
);
create table if not exists experiences (
  id serial primary key,
  minimum int not null,
  maximum int not null
);
create table if not exists coordinates (
    id serial primary key,
    latitude float not null,
    longitude float not null
);
create table if not exists companies (
    id serial primary key,
    name text unique not null,
    size int not null
);
-- level 2 tables
create table if not exists roles (
    id serial primary key,
    title_id int not null,
    name text unique not null,
    skills text unique not null,
    responsibilities text unique not null,
    description text unique not null,
    foreign key(title_id) references titles(id)
);
create table if not exists locations (
    id serial primary key,
    city_id int not null,
    country_id int not null,
    coordinate_id int not null,
    foreign key (city_id) references cities(id),
    foreign key (country_id) references countries(id),
    foreign key (coordinate_id) references coordinates(id)
);
create table if not exists profiles (
    id serial primary key,
    company_id int not null,
    sector_id int not null,
    industry_id int not null,
    country_id int not null,
    state varchar(200) not null,
    zip varchar(50) not null,
    website text not null,
    ticker varchar(10) not null,
    ceo varchar(255)
);
create table if not exists posts (
    id serial primary key,
    posting_date date not null,
    preference_id int not null,
    experience_id int not null,
    qualification_id int not null,
    salary_id int not null,
    location_id int not null,
    coordinate_id int not null,
    work_type_id int not null,
    role_id int not null,
    portal_id int not null,
    company_id int not null,
    foreign key (preference_id) references post_preferences(id),
    foreign key (experience_id) references experiences(id),
    foreign key (qualification_id) references qualifications(id),
    foreign key (salary_id) references salaries(id),
    foreign key (location_id) references locations(id),
    foreign key (coordinate_id) references coordinates(id),
    foreign key (work_type_id) references work_types(id),
    foreign key (role_id) references roles(id),
    foreign key (portal_id) references portals(id),
    foreign key (company_id) references companies(id)
);
create table if not exists benefits (
    id serial primary key,
    data text
);
create table if not exists post_benefits(
    id serial primary key,
    post_id int not null,
    benefit_id int not null,
    foreign key (post_id) references posts(id),
    foreign key (benefit_id) references benefits(id)
)


