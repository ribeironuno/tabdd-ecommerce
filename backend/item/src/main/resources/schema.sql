CREATE TABLE warehouse_product_stock
(
    product_id     VARCHAR(255) NOT NULL,
    warehouse_code VARCHAR(255) NOT NULL,
    live_stock     INT,
    stock          INT,
    min_stock      INT,
    PRIMARY KEY (product_id, warehouse_code)
);

select * from warehouse_product_stock;