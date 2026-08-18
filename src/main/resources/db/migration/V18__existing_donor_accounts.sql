-- Les 4 donneurs ajoutés en V9 n'avaient pas de compte de connexion. Username = leur email
-- (déjà renseigné), même mot de passe de démo (Passer123!) que le reste des comptes de test.
-- Awa Diop (id 1) a déjà un compte depuis V3.
INSERT INTO app_user (username, password_hash, phone, role, donor_id)
SELECT email, '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', phone, 'DONOR', id
FROM donor
WHERE email IS NOT NULL
  AND id NOT IN (SELECT donor_id FROM app_user WHERE donor_id IS NOT NULL);
