ALTER TABLE donor ADD COLUMN email VARCHAR(150);
ALTER TABLE donor ADD COLUMN birth_date DATE;
ALTER TABLE donor ADD COLUMN sexe VARCHAR(1) CHECK (sexe IN ('M', 'F'));

-- Complète la fiche existante d'Awa Diop
UPDATE donor SET email = NULL, birth_date = '1984-11-18', sexe = 'F' WHERE id = 1;

-- Nouveaux donneurs.
-- NB: la date de naissance d'Alexis NGODJI était donnée comme "2002-15-11" (invalide, aucun
-- mois 15) - interprétée ici comme 15/11/2002 (jour et mois inversés). A corriger si ce n'est
-- pas la bonne date.
INSERT INTO donor (name, blood_group, zone, phone, last_donation, total_donations, donor_number, sexe, email, birth_date) VALUES
('Mansour DIOP', 'O_POS', 'Liberté 6', '70 781 70 41', '2025-10-05', 8, '1023401', 'M', 'masslee2403@gmail.com', '2002-03-24'),
('Falilou DIAGNE', 'B_POS', 'Guédiawaye', '78 122 24 46', '2026-07-19', 23, '1005490', 'M', 'falilou1999@gmail.com', '1999-11-23'),
('Maimouna SOW', 'A_POS', 'Pikine', '77 131 99 77', '2026-07-19', 34, '1239876', 'F', 'maimounasow1410@gmail.com', '2004-10-14'),
('Alexis NGODJI', 'AB_POS', 'Ouakam', '78 718 07 41', '2024-10-12', 0, '1987576', 'M', 'alexismandongodji@gmail.com', '2002-11-15');
