alter table public.tour_users
    add column account_role varchar(20) not null default 'user',
    add constraint tour_users_account_role_check
        check(account_role in ('user','operator','admin'));