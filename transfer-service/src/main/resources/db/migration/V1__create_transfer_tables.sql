create table if not exists processed_events (
    event_id uuid primary key,
    processed_at timestamp with time zone not null default current_timestamp
);

create table if not exists transfers (
    transfer_id uuid primary key,
    source_account_id uuid not null,
    destination_account_id uuid not null,
    amount numeric(19, 2) not null,
    currency varchar(3) not null,
    status varchar(32) not null,
    created_at timestamp with time zone not null default current_timestamp
);

create table if not exists outbox_events (
    outbox_id uuid primary key,
    aggregate_id uuid not null,
    exchange_name varchar(255) not null,
    routing_key varchar(255) not null,
    payload_json text not null,
    created_at timestamp with time zone not null default current_timestamp,
    published_at timestamp with time zone
);

create index if not exists idx_outbox_events_unpublished
    on outbox_events (published_at, created_at);
