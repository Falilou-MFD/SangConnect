ALTER TABLE donor ADD COLUMN donor_number VARCHAR(7) UNIQUE;
UPDATE donor SET donor_number = '1000001' WHERE id = 1;
ALTER TABLE donor ALTER COLUMN donor_number SET NOT NULL;

CREATE TABLE donation (
    id             BIGSERIAL PRIMARY KEY,
    donor_id       BIGINT NOT NULL REFERENCES donor(id),
    donation_date  DATE NOT NULL,
    status         VARCHAR(30) NOT NULL,
    hemoglobin     DOUBLE PRECISION,
    notes          VARCHAR(255)
);

INSERT INTO donation (donor_id, donation_date, status, hemoglobin, notes) VALUES
(1, '2026-04-02', 'Validé', 14.2, 'Don du sang total - 450 mL'),
(1, '2025-11-14', 'Validé', 13.8, 'Don du sang total - 450 mL'),
(1, '2025-06-20', 'Reporté', 11.9, 'Taux d''hémoglobine insuffisant');
