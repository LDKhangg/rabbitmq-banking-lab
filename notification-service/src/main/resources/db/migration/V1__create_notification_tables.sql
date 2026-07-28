create table if not exists processed_events (
    event_id uuid primary key,
    processed_at timestamp with time zone not null default current_timestamp
);

create table if not exists notifications (
    id bigserial primary key,
    message text not null,
    created_at timestamp with time zone not null default current_timestamp
);
