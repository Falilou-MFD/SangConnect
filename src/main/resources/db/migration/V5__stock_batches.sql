CREATE TABLE stock_batch (
    id            BIGSERIAL PRIMARY KEY,
    bank_id       BIGINT NOT NULL REFERENCES blood_bank(id) ON DELETE CASCADE,
    blood_group   VARCHAR(10) NOT NULL,
    product_type  VARCHAR(20) NOT NULL,
    quantity      INTEGER NOT NULL,
    collected_at  DATE NOT NULL,
    expires_at    DATE NOT NULL
);

CREATE INDEX idx_stock_batch_bank ON stock_batch(bank_id);
CREATE INDEX idx_stock_batch_expiry ON stock_batch(expires_at);

-- Reprise des stocks CGR existants (blood_stock) en lots, avec des dates de collecte
-- étalées sur les 3 dernières semaines pour obtenir des DLC variées dès la démo.
INSERT INTO stock_batch (bank_id, blood_group, product_type, quantity, collected_at, expires_at)
SELECT bank_id, blood_group, 'CGR', quantity,
       CURRENT_DATE - (floor(random() * 20))::int,
       CURRENT_DATE - (floor(random() * 20))::int + 42
FROM blood_stock
WHERE quantity > 0;

-- Ajout de lots de plaquettes et de plasma pour illustrer les autres produits (proportions arbitraires de démo).
INSERT INTO stock_batch (bank_id, blood_group, product_type, quantity, collected_at, expires_at)
SELECT bank_id, blood_group, 'PLAQUETTES', GREATEST(1, quantity / 5),
       CURRENT_DATE - 1, CURRENT_DATE - 1 + 5
FROM blood_stock
WHERE quantity > 0;

INSERT INTO stock_batch (bank_id, blood_group, product_type, quantity, collected_at, expires_at)
SELECT bank_id, blood_group, 'PLASMA', GREATEST(1, quantity / 3),
       CURRENT_DATE - 10, CURRENT_DATE - 10 + 365
FROM blood_stock
WHERE quantity > 0;

DROP TABLE blood_stock;
