create table public.tour_departures(
    id bigint generated always as identity primary key,
    route_id bigint not null
        references public.tour_routes(id) on delete restrict,
    start_date date not null,
    end_date date not null,
    price numeric(10,2) not null check(price >= 0),
    capacity integer not null check(capacity > 0 ),
    status varchar(20) not null default 'draft'
        check(status in ('draft','published','cancelled')),
    check(end_date >=start_date)
);