alter table public.tour_users
    add column password_hash text,
    add constraint tour_users_password_hash_check
        check(password_hash is null or btrim(password_hash) <> '');