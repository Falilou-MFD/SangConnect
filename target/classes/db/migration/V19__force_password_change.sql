ALTER TABLE app_user ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT false;

-- Les comptes créés en masse avec le mot de passe de démo (banques V17, donneurs existants V18)
-- doivent le changer à la première connexion. Les comptes de démo "historiques" (Awa, admin,
-- banque.fann) restent inchangés pour ne pas casser les identifiants déjà communiqués/utilisés
-- pendant les tests - à faire pointer aussi sur true avant toute vraie mise en production.
UPDATE app_user SET must_change_password = true
WHERE username IN (
    'banque.dantec@sangconnect.sn', 'banque.principal@sangconnect.sn', 'banque.pouye@sangconnect.sn',
    'banque.pikine@sangconnect.sn', 'banque.dalaljamm@sangconnect.sn', 'banque.thies@sangconnect.sn',
    'banque.touba@sangconnect.sn'
) OR donor_id IN (
    SELECT id FROM donor WHERE email IN (
        'masslee2403@gmail.com', 'falilou1999@gmail.com', 'maimounasow1410@gmail.com', 'alexismandongodji@gmail.com'
    )
);
