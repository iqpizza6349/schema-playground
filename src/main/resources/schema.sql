/* Project */
create table if not exists project (
    id bigint not null,
    name varchar(255) not null,
    target_dialect varchar(32) not null,

    constraint project_pk primary key (id)
);

create unique index if not exists project_uk
on project(name);

/* Table */
create table if not exists table_definition (
    id bigint not null,
    project_id bigint not null,
    name varchar(255) not null,
    pk_column_names varchar(500),

    constraint table_definition_pk primary key (id)
);

create index if not exists table_definition_uk
on table_definition(project_id, name);

/* Columns */
create table if not exists table_column (
    table_id bigint not null,
    name varchar(255) not null,
    logical_type varchar(16) not null,
    column_length int,
    column_scale int,
    is_nullable boolean,
    default_value varchar(255),

    constraint table_column_pk primary key (table_id, name)
);

/* Unique Constraints */
create table if not exists table_unique_constraint (
    table_id bigint not null,
    constraint_name varchar(255) not null,
    uk_column_names varchar(500),

    constraint table_unique_constraint_pk primary key (table_id, constraint_name)
);

/* Index */
create table if not exists table_index (
    table_id bigint not null,
    index_name varchar(255) not null,
    idx_column_names varchar(500),
    is_unique boolean,

    constraint table_index_pk primary key (table_id, index_name)
);
