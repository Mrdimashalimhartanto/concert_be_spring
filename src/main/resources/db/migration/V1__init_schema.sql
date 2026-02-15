-- ========================================
-- 1. CONCERTS
-- ========================================
create table concerts (
    id bigserial primary key,
    name varchar(200) not null,
    artist varchar(200) not null,
    venue varchar(200) not null,
    start_time timestamp not null,
    status varchar(30) not null,
    created_at timestamp not null,
    updated_at timestamp not null
);

alter table concerts
add constraint ck_concert_status
check (status in ('DRAFT','UPCOMING','ONGOING','COMPLETED','CANCELLED'));

create index idx_concert_start_time on concerts(start_time);
create index idx_concert_status on concerts(status);


-- ========================================
-- 2. TICKET CATEGORIES
-- ========================================
create table ticket_categories (
    id bigserial primary key,
    concert_id bigint not null references concerts(id) on delete cascade,
    type varchar(30) not null,
    price numeric(14,2) not null,
    created_at timestamp not null,
    updated_at timestamp not null
);

alter table ticket_categories
add constraint ck_ticket_category_type
check (type in ('VIP','STANDARD','GENERAL'));

alter table ticket_categories
add constraint uk_ticket_category_concert_type
unique (concert_id, type);

create index idx_ticket_category_concert on ticket_categories(concert_id);


-- ========================================
-- 3. INVENTORIES
-- ========================================
create table inventories (
    id bigserial primary key,
    ticket_category_id bigint not null unique references ticket_categories(id) on delete cascade,
    total_seats int not null,
    available_seats int not null,
    reserved_seats int not null,
    version bigint,
    created_at timestamp not null,
    updated_at timestamp not null
);

create index idx_inventory_category on inventories(ticket_category_id);


-- ========================================
-- 4. BOOKINGS
-- ========================================
create table bookings (
    id bigserial primary key,
    concert_id bigint not null references concerts(id) on delete cascade,
    ticket_category_id bigint not null references ticket_categories(id),
    buyer_name varchar(200) not null,
    buyer_email varchar(200) not null,
    qty int not null,
    price_per_ticket numeric(14,2) not null,
    state varchar(30) not null,
    payment_method varchar(30) not null,
    expires_at timestamp not null,
    created_at timestamp not null,
    updated_at timestamp not null
);

alter table bookings
add constraint ck_booking_state
check (state in ('PENDING_PAYMENT','CONFIRMED','PAID','CANCELLED','EXPIRED','REFUNDED','DELIVERED'));

alter table bookings
add constraint ck_booking_payment_method
check (payment_method in ('CREDIT_CARD','DIGITAL_WALLET','BANK_TRANSFER'));

create index idx_booking_concert on bookings(concert_id);
create index idx_booking_expires_at on bookings(expires_at);


-- ========================================
-- 5. TRANSACTIONS
-- ========================================
create table transactions (
    id bigserial primary key,
    booking_id bigint not null unique references bookings(id) on delete cascade,
    payment_method varchar(30) not null,
    amount numeric(14,2) not null,
    status varchar(30) not null,
    created_at timestamp not null,
    updated_at timestamp not null
);

alter table transactions
add constraint ck_transaction_payment_method
check (payment_method in ('CREDIT_CARD','DIGITAL_WALLET','BANK_TRANSFER'));

alter table transactions
add constraint ck_transaction_status
check (status in ('INITIATED','PAID','FAILED','REFUNDED'));

create index idx_trx_status on transactions(status);


-- ========================================
-- 6. LEDGER
-- ========================================
create table ledger_entries (
    id bigserial primary key,
    booking_id bigint not null references bookings(id) on delete cascade,
    type varchar(30) not null,
    amount numeric(14,2) not null,
    description varchar(500),
    created_at timestamp not null
);

alter table ledger_entries
add constraint ck_ledger_type
check (type in ('RESERVE','PAYMENT','RELEASE','REFUND'));

create index idx_ledger_booking on ledger_entries(booking_id);


-- ========================================
-- 7. IDEMPOTENCY KEYS
-- ========================================
create table idempotency_keys (
    id bigserial primary key,
    key varchar(120) not null unique,
    status varchar(30) not null,
    response_code int,
    response_body text,
    locked_at timestamp not null,
    expires_at timestamp not null
);

alter table idempotency_keys
add constraint ck_idempotency_status
check (status in ('IN_PROGRESS','COMPLETED','FAILED'));


-- ========================================
-- 8. ANALYTICS VIEW (FIXED - no capacity column)
-- ========================================
create or replace view concert_analytics as
select
    c.id as concert_id,
    c.name,
    coalesce(sum(b.qty), 0) as sold_tickets,
    coalesce(sum(b.price_per_ticket * b.qty), 0) as total_revenue
from concerts c
left join bookings b
  on c.id = b.concert_id
 and b.state in ('PAID','DELIVERED')
group by c.id, c.name;

