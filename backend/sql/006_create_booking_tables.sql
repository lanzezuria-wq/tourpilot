create table public.tour_users(
    id bigint generated always as identity primary key,
    username varchar(64) not null unique check (btrim(username) <>'')
);
create table public.tour_bookings(
    id bigint generated always as identity primary key,
    departure_id bigint not null references public.tour_departures(id) on delete restrict,
    user_id bigint not null references public.tour_users(id) on delete restrict,
    traveler_count integer not null check (traveler_count > 0),
    status varchar(20) not null default 'pending'
        check (status in ('pending','approved','rejected','cancelled')),
    created_at timestamptz not null default current_timestamp
);

create unique index tour_bookings_active_user_departure_idx
    on public.tour_bookings(user_id, departure_id)
    where status in ('pending','approved');