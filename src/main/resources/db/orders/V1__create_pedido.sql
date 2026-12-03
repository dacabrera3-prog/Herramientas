CREATE TABLE pedido (
    id BIGSERIAL PRIMARY KEY,
    customer_name VARCHAR(150) NOT NULL,
    status VARCHAR(20) NOT NULL,
    verification_code VARCHAR(6) NOT NULL,
    items_json TEXT NOT NULL
);

CREATE UNIQUE INDEX uq_pedido_customer_pending
    ON pedido (LOWER(customer_name))
    WHERE status = 'PENDIENTE';
