CREATE TABLE monthly_collection_history (
    id BIGSERIAL PRIMARY KEY,
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    total_collected INTEGER NOT NULL
);

-- Historique SYNTHETIQUE genere pour la demo (pas de vraies donnees de collecte).
-- Motif : creux recurrent en mars (~40% sous la moyenne), leger effet de bord fev/avril.
-- A REMPLACER par un vrai historique des dons des que les donnees existent.
INSERT INTO monthly_collection_history (year, month, total_collected) VALUES
(2024, 1, 4677),
(2024, 2, 3579),
(2024, 3, 2430),
(2024, 4, 3901),
(2024, 5, 4490),
(2024, 6, 4475),
(2024, 7, 4464),
(2024, 8, 4421),
(2024, 9, 4727),
(2024, 10, 4402),
(2024, 11, 4696),
(2024, 12, 4729),
(2025, 1, 4806),
(2025, 2, 3801),
(2025, 3, 2462),
(2025, 4, 3824),
(2025, 5, 4566),
(2025, 6, 4366),
(2025, 7, 4365),
(2025, 8, 4397),
(2025, 9, 4461),
(2025, 10, 4469),
(2025, 11, 4608),
(2025, 12, 4658),
(2026, 1, 4363),
(2026, 2, 3809),
(2026, 3, 2519),
(2026, 4, 3888),
(2026, 5, 4682),
(2026, 6, 4709),
(2026, 7, 4629);
