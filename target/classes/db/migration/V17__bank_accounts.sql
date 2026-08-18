-- Un compte "banque" par établissement, même mot de passe de démo que le reste (Passer123!).
-- CHNU de Fann (id 3) a déjà un compte depuis V3, on ne le retouche pas.
INSERT INTO app_user (username, password_hash, phone, role, bank_id) VALUES
('banque.dantec@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 889 38 00', 'BANK', 1),
('banque.principal@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 839 50 50', 'BANK', 2),
('banque.pouye@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 869 02 50', 'BANK', 4),
('banque.pikine@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 854 12 00', 'BANK', 5),
('banque.dalaljamm@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 836 70 00', 'BANK', 6),
('banque.thies@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 951 10 04', 'BANK', 7),
('banque.touba@sangconnect.sn', '$2b$10$uWbXOCEdCZY9M2eYLJR0Gehv1TW1AbWaIvO1GCvcvbecrgtgzrAJi', '33 978 00 12', 'BANK', 8);
