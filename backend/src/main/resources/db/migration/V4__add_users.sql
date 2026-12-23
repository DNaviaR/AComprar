-- Usuarios y propiedad de los datos: cada usuario solo ve sus productos y listas.
CREATE TABLE app_user (
    id            BIGSERIAL    PRIMARY KEY,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_app_user_email ON app_user (lower(email));

-- Los datos creados antes de existir usuarios no tienen dueño. Como la aplicación aún no está
-- en producción, se borran en lugar de asignarlos a nadie.
DELETE FROM list_item;
DELETE FROM shopping_list;
DELETE FROM product;

ALTER TABLE product
    ADD COLUMN user_id BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE;
DROP INDEX ux_product_name;
CREATE UNIQUE INDEX ux_product_user_name ON product (user_id, lower(name));

ALTER TABLE shopping_list
    ADD COLUMN user_id BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE;
ALTER TABLE shopping_list DROP CONSTRAINT ux_shopping_list_month;
ALTER TABLE shopping_list ADD CONSTRAINT ux_shopping_list_user_month UNIQUE (user_id, year, month);
