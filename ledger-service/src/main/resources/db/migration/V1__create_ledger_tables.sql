create table if not exists processed_events (
    event_id uuid primary key,
    processed_at timestamp with time zone not null default current_timestamp
);

create table if not exists ledger_entries (
    id bigserial primary key,
    transfer_id uuid not null,
    account_id uuid not null,
    amount numeric(19, 2) not null,
    currency varchar(3) not null,
    type varchar(16) not null,
    created_at timestamp with time zone not null default current_timestamp
);
