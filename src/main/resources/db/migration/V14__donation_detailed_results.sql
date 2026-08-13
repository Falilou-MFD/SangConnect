ALTER TABLE donation ADD COLUMN ist_syphilis_result VARCHAR(30);
ALTER TABLE donation ADD COLUMN hepatite_a_result VARCHAR(30);
ALTER TABLE donation ADD COLUMN hepatite_b_result VARCHAR(30);
ALTER TABLE donation ADD COLUMN hepatite_c_result VARCHAR(30);
ALTER TABLE donation ADD COLUMN volume_ml INTEGER NOT NULL DEFAULT 450;

-- Reprend l'ancien résultat générique "hepatites_result" vers les 3 résultats détaillés.
UPDATE donation SET
    ist_syphilis_result = 'Négatif',
    hepatite_a_result = COALESCE(hepatites_result, 'Négatif'),
    hepatite_b_result = COALESCE(hepatites_result, 'Négatif'),
    hepatite_c_result = COALESCE(hepatites_result, 'Négatif');

ALTER TABLE donation DROP COLUMN hepatites_result;
