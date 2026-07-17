CREATE TABLE blood_bank (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(150) NOT NULL,
    type         VARCHAR(50),
    zone         VARCHAR(100),
    phone        VARCHAR(30),
    hours        VARCHAR(30),
    distance_km  DOUBLE PRECISION
);

CREATE TABLE blood_stock (
    bank_id      BIGINT NOT NULL REFERENCES blood_bank(id) ON DELETE CASCADE,
    blood_group  VARCHAR(10) NOT NULL,
    quantity     INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (bank_id, blood_group)
);

CREATE TABLE donor (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(150) NOT NULL,
    blood_group      VARCHAR(10) NOT NULL,
    zone             VARCHAR(100),
    phone            VARCHAR(30),
    last_donation    DATE,
    total_donations  INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE alert (
    id              BIGSERIAL PRIMARY KEY,
    bank_id         BIGINT NOT NULL REFERENCES blood_bank(id),
    blood_group     VARCHAR(10) NOT NULL,
    urgency         VARCHAR(20),
    responders      INTEGER NOT NULL DEFAULT 0,
    notified_count  INTEGER NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT now(),
    active          BOOLEAN NOT NULL DEFAULT true
);

CREATE INDEX idx_alert_active ON alert(active);
CREATE INDEX idx_blood_stock_group ON blood_stock(blood_group);
