-- ==========================================================================
-- Esquema de base de datos de la tienda (MySQL)
-- Equivalente a las migraciones Doctrine del proyecto Symfony original:
--   Version20261125083731 -> CREATE TABLE team
--   Version20261125085737 -> ALTER TABLE team ADD photo
--   Version20261125091158 -> CREATE TABLE product
--   Version20261209084526 -> CREATE TABLE user
-- ==========================================================================

CREATE DATABASE IF NOT EXISTS tienda
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tienda;

CREATE TABLE IF NOT EXISTS team (
    id INT AUTO_INCREMENT NOT NULL,
    name VARCHAR(255) NOT NULL,
    designation VARCHAR(255) NOT NULL,
    photo VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
) DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS product (
    id INT AUTO_INCREMENT NOT NULL,
    name VARCHAR(255) NOT NULL,
    photo VARCHAR(255) DEFAULT NULL,
    price DOUBLE PRECISION NOT NULL,
    PRIMARY KEY (id)
) DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS user (
    id INT AUTO_INCREMENT NOT NULL,
    email VARCHAR(180) NOT NULL,
    roles JSON NOT NULL,
    password VARCHAR(255) NOT NULL,
    UNIQUE INDEX UNIQ_IDENTIFIER_EMAIL (email),
    PRIMARY KEY (id)
) DEFAULT CHARACTER SET utf8mb4;

-- --------------------------------------------------------------------------
-- Usuario administrador de ejemplo (email: admin@tienda.com / password: admin123)
-- El hash es BCrypt, el mismo algoritmo que usaba Symfony ('auto').
-- Los usuarios creados con Symfony ($2y$...) siguen siendo válidos:
-- Spring Security acepta los prefijos $2a$, $2b$ y $2y$.
-- --------------------------------------------------------------------------
INSERT INTO user (email, roles, password)
VALUES ('admin@tienda.com', '["ROLE_ADMIN"]',
        '$2b$10$vmDxpewfVqtyL.CNpp9j0OO1FjB6j4B8w7jY9TFcpkzz2x4Krv84K')
ON DUPLICATE KEY UPDATE email = email;
