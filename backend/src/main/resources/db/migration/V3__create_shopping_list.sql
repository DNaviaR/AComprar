-- Una lista por mes y sus líneas (producto + cantidad + precios).
CREATE TABLE shopping_list (
    id         BIGSERIAL      PRIMARY KEY,
    year       INTEGER        NOT NULL CHECK (year BETWEEN 2000 AND 2100),
    month      INTEGER        NOT NULL CHECK (month BETWEEN 1 AND 12),
    budget     NUMERIC(10, 2) CHECK (budget >= 0),
    created_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ux_shopping_list_month UNIQUE (year, month)
);

CREATE TABLE list_item (
    id                   BIGSERIAL      PRIMARY KEY,
    list_id              BIGINT         NOT NULL REFERENCES shopping_list (id) ON DELETE CASCADE,
    -- Sin ON DELETE: no se puede borrar un producto que está en alguna lista.
    product_id           BIGINT         NOT NULL REFERENCES product (id),
    quantity             NUMERIC(10, 3) NOT NULL CHECK (quantity > 0),
    estimated_unit_price NUMERIC(10, 2) CHECK (estimated_unit_price >= 0),
    paid_amount          NUMERIC(10, 2) CHECK (paid_amount >= 0),
    purchased            BOOLEAN        NOT NULL DEFAULT FALSE,
    CONSTRAINT ux_list_item_product UNIQUE (list_id, product_id)
);

CREATE INDEX ix_list_item_product ON list_item (product_id);
