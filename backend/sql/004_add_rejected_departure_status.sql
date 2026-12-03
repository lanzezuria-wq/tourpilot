alter table public.tour_departures
    drop constraint tour_departures_status_check,
    add constraint tour_departures_status_check
        check (status in ('draft', 'published', 'rejected','cancelled'));
