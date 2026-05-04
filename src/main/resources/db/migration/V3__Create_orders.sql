CREATE TABLE orders
(
    id         SERIAL PRIMARY KEY,
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status     VARCHAR(50) NOT NULL,
    client_id  INTEGER     REFERENCES clients (id) ON DELETE SET NULL
);