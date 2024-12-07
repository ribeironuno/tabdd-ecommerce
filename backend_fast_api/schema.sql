create table customers
(
    id              number(19, 0)      not null,
    account_id      raw(16)            not null unique,
    vat_number      varchar2(255 char) not null,
    name            varchar2(255 char) not null,
    code            varchar2(255 char) not null unique,
    email           varchar2(255 char) not null unique,
    password        varchar2(255 char) not null,
    acceptance_date date               not null,
    loyalty_points  number(10, 0)      not null,
    country         varchar2(255 char) not null,
    city            varchar2(255 char) not null,
    street          varchar2(255 char) not null,
    postal_code     varchar2(255 char) not null,
    primary key (id)
);

create table vouchers
(
    id          number(19, 0) not null,
    public_id   raw(16)       not null unique,
    customer_id number(19, 0) not null,
    expires_at  date          not null,
    value       float(24)     not null,
    used        number(1, 0)  not null,
    primary key (id, customer_id)
);

alter table vouchers
    add constraint vouchers_fk foreign key (customer_id) references customers (id);

create table orders
(
    id                 number(19, 0)      not null,
    public_id          raw(16)            not null unique,
    customer_id        number(19, 0)      not null,
    created_at         date               not null,
    shipping_code      varchar2(255 char) unique,
    voucher_id         number(19, 0) unique,
    total              float(24)          not null,
    discount           float(24)          not null,
    shipping_fee       float(24)          not null,
    status             number(3, 0)       not null check (status between 1 and 6),
    country            varchar2(255 char) not null,
    city               varchar2(255 char) not null,
    street             varchar2(255 char) not null,
    postal_code        varchar2(255 char) not null,
    preparation_time_h number(19, 0),
    delivery_time_h    number(19, 0),
    primary key (id)
);

alter table orders
    add constraint orders_fk_customer foreign key (customer_id) references customers (id);

alter table orders
    add constraint orders_fk_voucher foreign key (voucher_id, customer_id) references vouchers (id, customer_id);

create table order_items
(
    id              number(19, 0)      not null,
    item_id         raw(16)            not null,
    order_id        number(19, 0)      not null,
    name            varchar2(255 char) not null,
    quantity        number(10, 0),
    unit_sale_price float(24)          not null,
    primary key (id, order_id)
);

alter table order_items
    add constraint order_items_fk_order foreign key (order_id) references orders (id);

create table order_logs
(
    id           number(19, 0) not null,
    order_id     number(19, 0) not null,
    created_at   date          not null,
    author       number(3, 0)  not null check (author between 1 and 2),
    order_status number(3, 0)  not null check (order_status between 1 and 6),
    notes        varchar2(255 char),
    country      varchar2(255 char),
    city         varchar2(255 char),
    street       varchar2(255 char),
    postal_code  varchar2(255 char),
    primary key (id, order_id)
);

alter table order_logs
    add constraint order_logs_fk foreign key (order_id) references orders (id);

create table backoffice_users
(
    id       number(19, 0)      not null,
    email    varchar2(255 char) not null unique,
    password varchar2(255 char) not null
);

CREATE TABLE warehouse_product_stock
(
    product_id   VARCHAR(255) NOT NULL,
    warehouse_code VARCHAR(255) NOT NULL,
    live_stock   INT,
    stock        INT,
    min_stock    INT,
    PRIMARY KEY (product_id, warehouse_code)
);

create sequence customers_seq start with 1 increment by 1;
create sequence orders_seq start with 1 increment by 1;
create sequence order_items_seq start with 1 increment by 1;
create sequence order_logs_seq start with 1 increment by 1;
create sequence vouchers_seq start with 1 increment by 1;
create sequence backoffice_users_seq start with 1 increment by 1;
CREATE INDEX index_orders_costumer_id_created_at ON ORDERS (CUSTOMER_ID, CREATED_AT);