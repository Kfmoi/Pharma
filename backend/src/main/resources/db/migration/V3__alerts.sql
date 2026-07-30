CREATE TABLE alert (
    id           BIGSERIAL PRIMARY KEY,
    pharmacy_id  BIGINT NOT NULL REFERENCES pharmacy(id),
    type         VARCHAR(50) NOT NULL,
    reference_id BIGINT NOT NULL,
    message      VARCHAR(500) NOT NULL,
    status       VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMP NOT NULL DEFAULT now(),
    resolved_at  TIMESTAMP
);

CREATE INDEX idx_alert_pharmacy_status ON alert (pharmacy_id, status);
