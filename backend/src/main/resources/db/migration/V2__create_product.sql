CREATE TABLE product (
    id            BIGSERIAL      PRIMARY KEY,
    name          VARCHAR(100)   NOT NULL,
    unit          VARCHAR(20)    NOT NULL,
    default_price NUMERIC(10, 2) CHECK (default_price >= 0),
    category_id   BIGINT         NOT NULL REFERENCES category (id)
);

CREATE UNIQUE INDEX ux_product_name ON product (lower(name));
CREATE INDEX ix_product_category ON product (category_id);
