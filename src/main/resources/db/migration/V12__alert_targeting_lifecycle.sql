ALTER TABLE alert ADD COLUMN scope VARCHAR(10) NOT NULL DEFAULT 'GLOBALE';
ALTER TABLE alert ADD COLUMN target_zone VARCHAR(100);
ALTER TABLE alert ADD COLUMN status VARCHAR(15) NOT NULL DEFAULT 'ACTIVE';

-- Reprise de l'ancien booléen 'active' vers le nouveau statut, puis suppression de la colonne.
UPDATE alert SET status = CASE WHEN active THEN 'ACTIVE' ELSE 'ANNULEE' END;
ALTER TABLE alert DROP COLUMN active;

ALTER TABLE donor ADD COLUMN alert_opt_in BOOLEAN NOT NULL DEFAULT false;

-- Les donneurs de démo existants sont opt-in pour que le ciblage soit testable tout de suite.
-- Les nouvelles inscriptions repartent du principe par défaut (false / case à cocher explicite).
UPDATE donor SET alert_opt_in = true;
