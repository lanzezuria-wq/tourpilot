alter table public.tour_departures
    add column review_deadline_at timestamptz,
    add column booking_deadline_at timestamptz,
    add constraint tour_departures_deadline_order_check
        check(
            review_deadline_at is null
            or(
                booking_deadline_at is not null
                and review_deadline_at < booking_deadline_at
            )
        );