create table if not exists users (
    id bigserial primary key,
    username varchar(50) not null unique,
    password_hash varchar(100) not null,
    email varchar(255) not null unique,
    phone varchar(20) unique,
    role varchar(20) not null check (role in ('ADMIN', 'EMPLOYER', 'FREELANCER')),
    status varchar(20) not null check (status in ('ENABLED', 'DISABLED')),
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create table if not exists tasks (
    id bigserial primary key,
    employer_id bigint not null references users(id),
    freelancer_id bigint references users(id),
    title varchar(120) not null,
    description text not null,
    budget numeric(12, 2) not null check (budget > 0),
    status varchar(20) not null check (status in ('OPEN', 'IN_PROGRESS', 'DELIVERED', 'COMPLETED', 'CLOSED')),
    published_at timestamp not null default now(),
    closed_at timestamp,
    close_reason varchar(500),
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create index if not exists idx_tasks_status on tasks(status);
create index if not exists idx_tasks_employer on tasks(employer_id);
create index if not exists idx_tasks_freelancer on tasks(freelancer_id);
create index if not exists idx_tasks_published_at on tasks(published_at);

create table if not exists task_assignments (
    id bigserial primary key,
    task_id bigint not null unique references tasks(id),
    freelancer_id bigint not null references users(id),
    accepted_at timestamp not null default now(),
    delivered_at timestamp,
    delivery_status varchar(20) not null check (delivery_status in ('NOT_DELIVERED', 'DELIVERED', 'CONFIRMED')),
    delivery_note text,
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create index if not exists idx_assignments_freelancer on task_assignments(freelancer_id);

create table if not exists task_reviews (
    id bigserial primary key,
    task_id bigint not null references tasks(id),
    employer_id bigint not null references users(id),
    freelancer_id bigint not null references users(id),
    reviewer_id bigint not null references users(id),
    reviewee_id bigint not null references users(id),
    content text not null,
    score integer not null check (score between 1 and 5),
    reviewed_at timestamp not null default now(),
    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    unique (task_id, reviewer_id)
);

create index if not exists idx_reviews_task on task_reviews(task_id);
create index if not exists idx_reviews_reviewee on task_reviews(reviewee_id);

create table if not exists payment_records (
    id bigserial primary key,
    task_id bigint not null references tasks(id),
    employer_id bigint not null references users(id),
    freelancer_id bigint not null references users(id),
    order_no varchar(64) not null unique,
    alipay_trade_no varchar(128),
    amount numeric(12, 2) not null check (amount > 0),
    status varchar(20) not null check (status in ('PENDING', 'PAID', 'REFUND_PENDING', 'REFUNDED', 'FAILED')),
    paid_at timestamp,
    refunded_at timestamp,
    callback_payload text,
    created_at timestamp not null default now(),
    updated_at timestamp not null default now()
);

create unique index if not exists uk_payment_paid_task on payment_records(task_id) where status = 'PAID';
create index if not exists idx_payment_status on payment_records(status);
