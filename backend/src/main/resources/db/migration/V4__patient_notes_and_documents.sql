CREATE TABLE patient_note (
    id          BIGSERIAL PRIMARY KEY,
    patient_id  BIGINT NOT NULL REFERENCES patient(id),
    author_id   BIGINT NOT NULL REFERENCES app_user(id),
    category    VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    content     VARCHAR(4000) NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_patient_note_patient ON patient_note (patient_id);

CREATE TABLE patient_document (
    id             BIGSERIAL PRIMARY KEY,
    patient_id     BIGINT NOT NULL REFERENCES patient(id),
    uploaded_by_id BIGINT NOT NULL REFERENCES app_user(id),
    type           VARCHAR(50) NOT NULL,
    filename       VARCHAR(255) NOT NULL,
    storage_path   VARCHAR(500) NOT NULL,
    content_type   VARCHAR(100),
    file_size      BIGINT,
    uploaded_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_patient_document_patient ON patient_document (patient_id);
