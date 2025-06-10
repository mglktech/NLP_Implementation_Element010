-- Job 141557 of 1620049 > |█▋                  |8.74%
-- Process finished with exit code 130 (I ended it)
-- Need to quash Coordinates, Locations, Experiences
-- Profiles, Salaries. All of these classes clearly fail to find duplicates properly.
-- todo: give City model a Country ID, name, latitude and longitude.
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
    country_id int not null,
    name varchar(255) not null,
    foreign key(country_id) references countries(id)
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
-- create table if not exists salaries (
--     id serial primary key,
--     currency character,
--     minimum int not null,
--     maximum int not null
-- );
-- create table if not exists coordinates (
--     id serial primary key,
--     latitude float not null,
--     longitude float not null
-- );
create table if not exists companies (
    id serial primary key,
    name text unique not null
);
-- level 2 tables
create table if not exists roles (
    id serial primary key,
    title_id int not null,
    name text unique not null,
    skills text not null,
    responsibilities text not null,
    description text not null,
    foreign key(title_id) references titles(id)
);
-- create table if not exists locations (
--     id serial primary key,
--     city_id int not null,
--     country_id int not null,
--     coordinate_id int not null,
--     foreign key (city_id) references cities(id),
--     foreign key (country_id) references countries(id),
--     foreign key (coordinate_id) references coordinates(id)
-- );
create table if not exists profiles (
    id serial primary key,
    company_id int not null,
    sector_id int not null,
    industry_id int not null,
    country_id int not null,
    state varchar(200) not null,
    zip varchar(50) not null,
    website text not null,
    ticker varchar(50) not null,
    ceo varchar(255)
);
create table if not exists posts (
    id serial primary key,
    posting_date date,
    preference_id int not null,
    experience_min_years int,
    experience_max_years int,
    qualification_id int not null,
    salary_minimum int,
    salary_maximum int,
    city_id int not null,
    work_type_id int not null,
    role_id int not null,
    portal_id int not null,
    company_id int not null,
    foreign key (preference_id) references post_preferences(id),
    foreign key (qualification_id) references qualifications(id),
    foreign key (city_id) references cities(id),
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
);

-- Index: company_data

-- DROP INDEX IF EXISTS public.company_data;

CREATE INDEX IF NOT EXISTS company_data
    ON public.companies USING btree
        (name COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
    WITH (deduplicate_items=True)
    TABLESPACE pg_default;


-- Index: countries_data_idx

-- DROP INDEX IF EXISTS public.countries_data_idx;

CREATE INDEX IF NOT EXISTS countries_data_idx
    ON public.countries USING btree
        (data COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
    WITH (deduplicate_items=True)
    TABLESPACE pg_default;

-- Index: industries_data_idx

-- DROP INDEX IF EXISTS public.industries_data_idx;

CREATE INDEX IF NOT EXISTS industries_data_idx
    ON public.industries USING btree
        (data COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
    WITH (deduplicate_items=True)
    TABLESPACE pg_default;




-- DROP INDEX IF EXISTS public.roles_name_skills_responsibilities_description_idx;

CREATE INDEX IF NOT EXISTS roles_name_skills_responsibilities_description_idx
    ON public.roles USING btree
        (name COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
    INCLUDE(name, skills, responsibilities, description)
    WITH (deduplicate_items=True)
    TABLESPACE pg_default;


-- Index: sectors_data_idx

-- DROP INDEX IF EXISTS public.sectors_data_idx;

CREATE INDEX IF NOT EXISTS sectors_data_idx
    ON public.sectors USING btree
        (data COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
    WITH (deduplicate_items=True)
    TABLESPACE pg_default;

-- Index: titles_data_idx

-- DROP INDEX IF EXISTS public.titles_data_idx;

CREATE INDEX IF NOT EXISTS titles_data_idx
    ON public.titles USING btree
        (data COLLATE pg_catalog."C" text_pattern_ops ASC NULLS LAST)
    WITH (deduplicate_items=True)
    TABLESPACE pg_default;