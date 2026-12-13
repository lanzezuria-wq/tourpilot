alter table public.tour_bookings
    add column reviewed_by bigint
        references public.tour_users(id) on delete restrict,
    add column reviewed_at timestamptz,
    add column rejection_reason text;