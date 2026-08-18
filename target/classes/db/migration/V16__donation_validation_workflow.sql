ALTER TABLE donation ADD COLUMN results_date DATE;
ALTER TABLE donation ADD COLUMN validation_status VARCHAR(25) NOT NULL DEFAULT 'VALIDE';
ALTER TABLE donation ADD COLUMN entered_by_username VARCHAR(150);
ALTER TABLE donation ADD COLUMN validated_by_username VARCHAR(150);
ALTER TABLE donation ADD COLUMN rejection_reason VARCHAR(500);
ALTER TABLE donation ADD COLUMN invalidated BOOLEAN NOT NULL DEFAULT false;
ALTER TABLE donation ADD COLUMN corrected_from_id BIGINT REFERENCES donation(id);

-- Les dons de démo existants sont considérés déjà validés (ils étaient affichables tels quels
-- avant l'introduction de ce workflow), avec une date de résultats = date du don + 5 jours à
-- titre d'exemple (donnée non disponible auparavant).
UPDATE donation SET results_date = donation_date + 5, validation_status = 'VALIDE',
                     validated_by_username = 'migration-v16' WHERE results_date IS NULL;

ALTER TABLE donation ALTER COLUMN results_date SET NOT NULL;
