create table public.tour_routes(
    id bigint generated always as identity primary key,
    name varchar(100) not null check (btrim(name) <> ''),
    destination varchar(100) not null check (btrim(destination) <>''),
    days integer not null check (days>0)
);