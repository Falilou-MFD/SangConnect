ALTER TABLE donation ADD COLUMN bank_id BIGINT REFERENCES blood_bank(id);
ALTER TABLE donation ADD COLUMN tension_arterielle VARCHAR(10);
ALTER TABLE donation ADD COLUMN hepatites_result VARCHAR(30);
ALTER TABLE donation ADD COLUMN vih_result VARCHAR(30);

-- Complète les 3 dons de démo existants (Awa Diop) avec des résultats plausibles.
UPDATE donation SET bank_id = 1, tension_arterielle = '12/8', hepatites_result = 'Négatif', vih_result = 'Négatif'
WHERE id IN (SELECT id FROM donation WHERE donor_id = 1 AND status = 'Validé');

UPDATE donation SET bank_id = 1, tension_arterielle = '10/6', hepatites_result = 'Négatif', vih_result = 'Négatif'
WHERE donor_id = 1 AND status = 'Reporté';
