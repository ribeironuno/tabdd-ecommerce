create table customer (loyalty_points number(10,0) not null, acceptance_date timestamp(6) not null, account_id varchar2(255 char) not null, code varchar2(255 char) not null, email varchar2(255 char) not null, name varchar2(255 char) not null, password varchar2(255 char) not null, vat_number varchar2(255 char) not null, primary key (account_id));
create table customer_address (customer_id varchar2(255 char) not null, id varchar2(255 char) not null, primary key (id));
create table order_address (id varchar2(255 char) not null, order_id varchar2(255 char) not null, primary key (id));
create table customer (acceptance_date date not null, loyalty_points number(10,0) not null, account_id varchar2(255 char) not null, code varchar2(255 char) not null, email varchar2(255 char) not null, name varchar2(255 char) not null, password varchar2(255 char) not null, vat_number varchar2(255 char) not null, primary key (account_id));
create table customer_address (customer_id varchar2(255 char) not null, id varchar2(255 char) not null, primary key (id));
create table order_address (id varchar2(255 char) not null, order_id varchar2(255 char) not null, primary key (id));
