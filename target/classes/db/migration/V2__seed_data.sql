INSERT INTO blood_bank (name, type, zone, phone, hours, distance_km) VALUES
('CNTS - Hopital Le Dantec', 'Centre national', 'Dakar-Plateau', '33 889 38 00', '24h/24', 2.1),
('Hopital Principal de Dakar', 'Hopital', 'Dakar-Plateau', '33 839 50 50', '06h-22h', 3.4),
('CHNU de Fann', 'CHU', 'Fann', '33 869 18 18', '24h/24', 4.0),
('Hopital Idrissa Pouye', 'Hopital', 'Grand Yoff', '33 869 02 50', '07h-20h', 6.2),
('Hopital de Pikine', 'Hopital', 'Pikine', '33 854 12 00', '07h-19h', 11.5),
('Hopital Dalal Jamm', 'Hopital', 'Guediawaye', '33 836 70 00', '24h/24', 14.8),
('Hopital Regional de Thies', 'Regional', 'Thies', '33 951 10 04', '24h/24', 71.0),
('Centre Matlaboul Fawzeyni', 'Regional', 'Touba', '33 978 00 12', '24h/24', 194.0);

-- Stocks par banque (dans l'ordre d'insertion ci-dessus : id 1..8)
INSERT INTO blood_stock (bank_id, blood_group, quantity) VALUES
(1,'O_NEG',2),(1,'O_POS',46),(1,'A_NEG',5),(1,'A_POS',38),(1,'B_NEG',3),(1,'B_POS',29),(1,'AB_NEG',1),(1,'AB_POS',9),
(2,'O_NEG',6),(2,'O_POS',62),(2,'A_NEG',9),(2,'A_POS',41),(2,'B_NEG',7),(2,'B_POS',33),(2,'AB_NEG',4),(2,'AB_POS',12),
(3,'O_NEG',1),(3,'O_POS',28),(3,'A_NEG',4),(3,'A_POS',22),(3,'B_NEG',2),(3,'B_POS',18),(3,'AB_NEG',2),(3,'AB_POS',6),
(4,'O_NEG',4),(4,'O_POS',35),(4,'A_NEG',6),(4,'A_POS',24),(4,'B_NEG',5),(4,'B_POS',19),(4,'AB_NEG',1),(4,'AB_POS',5),
(5,'O_NEG',3),(5,'O_POS',22),(5,'A_NEG',3),(5,'A_POS',17),(5,'B_NEG',2),(5,'B_POS',14),(5,'AB_NEG',0),(5,'AB_POS',4),
(6,'O_NEG',8),(6,'O_POS',54),(6,'A_NEG',11),(6,'A_POS',39),(6,'B_NEG',6),(6,'B_POS',30),(6,'AB_NEG',5),(6,'AB_POS',13),
(7,'O_NEG',5),(7,'O_POS',40),(7,'A_NEG',7),(7,'A_POS',28),(7,'B_NEG',4),(7,'B_POS',22),(7,'AB_NEG',2),(7,'AB_POS',8),
(8,'O_NEG',9),(8,'O_POS',70),(8,'A_NEG',14),(8,'A_POS',52),(8,'B_NEG',9),(8,'B_POS',44),(8,'AB_NEG',6),(8,'AB_POS',17);

INSERT INTO donor (name, blood_group, zone, phone, last_donation, total_donations) VALUES
('Awa Diop', 'O_NEG', 'Dakar-Plateau', '77 123 45 67', '2026-04-02', 6);

-- Alerte active liee au CHNU de Fann (id 3)
INSERT INTO alert (bank_id, blood_group, urgency, responders, notified_count, created_at) VALUES
(3, 'O_NEG', 'Critique', 3, 148, now() - interval '22 minutes');
