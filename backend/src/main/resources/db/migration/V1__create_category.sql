-- Primera migración: categorías de producto con datos iniciales.
CREATE TABLE category (
    id   BIGSERIAL    PRIMARY KEY,
    name VARCHAR(50)  NOT NULL UNIQUE
);

INSERT INTO category (name) VALUES
    ('Frutas y verduras'),
    ('Carne y pescado'),
    ('Lácteos y huevos'),
    ('Despensa'),
    ('Bebidas'),
    ('Limpieza'),
    ('Higiene'),
    ('Otros');
