CREATE TABLE app_user (
    id             BIGSERIAL PRIMARY KEY,
    username       VARCHAR(150) NOT NULL UNIQUE,
    password_hash  VARCHAR(100) NOT NULL,
    phone          VARCHAR(30),
    role           VARCHAR(20) NOT NULL,
    donor_id       BIGINT REFERENCES donor(id),
    bank_id        BIGINT REFERENCES blood_bank(id),
    enabled        BOOLEAN NOT NULL DEFAULT true
);

-- Mot de passe de démo pour les 3 comptes ci-dessous : Passer123!
-- (hash BCrypt, à ne JAMAIS garder tel quel en production - créer un vrai flux d'inscription)

-- Compte donneur, lié à Awa Diop (donor id 1)
INSERT INTO app_user (username, password_hash, phone, role, donor_id) VALUES
('awa.diop@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '77 123 45 67', 'DONOR', 1);

-- Compte banque, lié au CHNU de Fann (bank id 3)
INSERT INTO app_user (username, password_hash, phone, role, bank_id) VALUES
('banque.fann@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 869 18 18', 'BANK', 3);

-- Compte admin national (CNTS)
INSERT INTO app_user (username, password_hash, phone, role) VALUES
('admin@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', NULL, 'ADMIN');
