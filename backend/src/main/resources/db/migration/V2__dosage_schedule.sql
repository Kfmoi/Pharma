CREATE TABLE dosage_schedule (
    id              BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL UNIQUE REFERENCES prescription(id),
    frequency       VARCHAR(255),
    times           VARCHAR(255),
    notes           VARCHAR(1000),
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);
