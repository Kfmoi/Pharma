CREATE TABLE pharmacy (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    address     VARCHAR(500),
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    pharmacy_id   BIGINT NOT NULL REFERENCES pharmacy(id),
    name          VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(50) NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE medication (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    ndc_code      VARCHAR(50),
    form          VARCHAR(100),
    strength      VARCHAR(100),
    manufacturer  VARCHAR(255),
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_medication_name ON medication (name);

CREATE TABLE inventory_batch (
    id                 BIGSERIAL PRIMARY KEY,
    medication_id      BIGINT NOT NULL REFERENCES medication(id),
    pharmacy_id        BIGINT NOT NULL REFERENCES pharmacy(id),
    lot_number         VARCHAR(100),
    quantity           INTEGER NOT NULL DEFAULT 0,
    expiration_date    DATE,
    reorder_threshold  INTEGER NOT NULL DEFAULT 0,
    created_at         TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_inventory_batch_pharmacy ON inventory_batch (pharmacy_id);
CREATE INDEX idx_inventory_batch_medication ON inventory_batch (medication_id);

CREATE TABLE patient (
    id            BIGSERIAL PRIMARY KEY,
    pharmacy_id   BIGINT NOT NULL REFERENCES pharmacy(id),
    name          VARCHAR(255) NOT NULL,
    date_of_birth DATE,
    allergies     VARCHAR(1000),
    phone         VARCHAR(50),
    email         VARCHAR(255),
    created_at    TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_patient_pharmacy ON patient (pharmacy_id);

CREATE TABLE prescription (
    id                 BIGSERIAL PRIMARY KEY,
    patient_id         BIGINT NOT NULL REFERENCES patient(id),
    medication_id      BIGINT NOT NULL REFERENCES medication(id),
    prescriber_name    VARCHAR(255),
    dosage_instructions VARCHAR(1000),
    quantity           INTEGER NOT NULL,
    refills_allowed    INTEGER NOT NULL DEFAULT 0,
    refills_remaining  INTEGER NOT NULL DEFAULT 0,
    start_date         DATE NOT NULL,
    created_at         TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_prescription_patient ON prescription (patient_id);
CREATE INDEX idx_prescription_medication ON prescription (medication_id);
