ALTER TABLE donor ALTER COLUMN blood_group DROP NOT NULL;

ALTER TABLE donor ADD COLUMN first_name VARCHAR(100);
ALTER TABLE donor ADD COLUMN last_name VARCHAR(100);
ALTER TABLE donor ADD COLUMN address VARCHAR(255);
ALTER TABLE donor ADD COLUMN profession VARCHAR(150);
ALTER TABLE donor ADD COLUMN emergency_contact_name VARCHAR(150);
ALTER TABLE donor ADD COLUMN emergency_contact_phone VARCHAR(30);
ALTER TABLE donor ADD COLUMN last_donation_place VARCHAR(150);
ALTER TABLE donor ADD COLUMN other_condition_text VARCHAR(255);
ALTER TABLE donor ADD COLUMN on_treatment BOOLEAN NOT NULL DEFAULT false;
ALTER TABLE donor ADD COLUMN treatment_details VARCHAR(255);
ALTER TABLE donor ADD COLUMN has_reduced_mobility BOOLEAN NOT NULL DEFAULT false;

CREATE TABLE donor_chronic_condition (
    donor_id BIGINT NOT NULL REFERENCES donor(id) ON DELETE CASCADE,
    condition_name VARCHAR(50) NOT NULL
);

-- Complète prénom/nom pour les donneurs déjà en base, en coupant le champ "name" existant
-- au premier espace (heuristique - à corriger manuellement si un nom composé est mal coupé).
UPDATE donor
SET first_name = split_part(name, ' ', 1),
    last_name = trim(substring(name from position(' ' in name)))
WHERE first_name IS NULL AND position(' ' in name) > 0;
