CREATE TABLE notification_log (
    id              BIGSERIAL PRIMARY KEY,
    order_id        BIGINT REFERENCES orders(id),
    customer_id     BIGINT REFERENCES customers(id),
    notification_type VARCHAR(50) NOT NULL,
    message         TEXT NOT NULL,
    status          VARCHAR(50) NOT NULL DEFAULT 'SENT',
    sent_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
