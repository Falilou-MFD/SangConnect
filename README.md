# SangConnect — Vaadin Flow + Spring Boot + PostgreSQL

Portage backend/frontend Java du prototype HTML `sangconnect.html`.

## Ce qui a été repris à l'identique
- Logique métier : compatibilité des groupes sanguins, seuils de stock (critique ≤3, faible ≤10),
  gestion des stocks par groupe/banque, alertes SOS, estimation du nombre de donneurs notifiés.
- Les 8 banques et données de démo du prototype (seed Flyway).
- Les 4 rôles (public, donneur, banque, admin) avec navigation dédiée.

## Ce qui a été volontairement simplifié (à en discuter si besoin)
- **Carte SVG animée avec pins** → remplacée par une Grid triée par distance. Vaadin Flow ne fait pas
  de custom CSS/SVG animé nativement ; une vraie carte nécessiterait d'intégrer Leaflet en JS.
- **Sélecteur de rôle** → simple ComboBox en session, sans authentification. En prod, remplacer par
  Spring Security avec de vrais comptes/rôles.
- **Horloge live / notifications temps réel entre utilisateurs** → non implémentées (nécessiteraient
  Vaadin Push / WebSocket). Actuellement chaque action est persistée en base mais un autre onglet ne
  se rafraîchit pas automatiquement.
- **Profil donneur** → prend le premier donneur en base (pas de login).

## Prérequis
- JDK 17+
- Maven 3.9+
- Docker (pour Postgres local) ou une instance PostgreSQL existante

## 1. Lancer PostgreSQL + pgAdmin
```bash
docker compose up -d
```
Cela lance :
- **PostgreSQL** (user/password : `sangconnect` / `change-me`, à changer avant tout déploiement réel
  — voir `src/main/resources/application.properties`)
- **pgAdmin** sur http://localhost:8082 (login : `admin@sangconnect.sn` / `change-me`, à changer aussi)

Dans pgAdmin, pour ajouter le serveur : *Add New Server* → onglet *Connection* → host `postgres`
(nom du service docker-compose, pas `localhost`), port `5432`, user `sangconnect`, password `change-me`.

## 2bis. Authentification
L'application utilise Spring Security + BCrypt. Les mots de passe sont hachés en base
(table `app_user`, colonne `password_hash`) — jamais en clair.

Comptes de démonstration (créés par la migration `V3__auth.sql`, mot de passe identique pour tous : `Passer123!`) :

| Rôle   | Identifiant                    | Lié à                  |
|--------|---------------------------------|-------------------------|
| Donneur| awa.diop@sangconnect.sn         | Fiche donneur "Awa Diop"|
| Banque | banque.fann@sangconnect.sn      | CHNU de Fann             |
| Admin  | admin@sangconnect.sn            | —                        |

⚠️ Ces comptes sont pour la démo uniquement. Il n'y a pas encore de formulaire d'inscription
(à faire si besoin) — actuellement, un nouveau compte se crée uniquement via une ligne SQL/Flyway.

## 3. Profil donneur (carte, QR, historique)
- **Carte donneur** : numéro à 7 chiffres (`donor.donor_number`) + QR code généré côté serveur
  (librairie ZXing, gratuite). Le QR pointe vers `/card/{numero}`, une page volontairement vide
  pour l'instant (prévue pour une vérification publique du statut du donneur plus tard).
- **Historique des dons** : cadenassé, déverrouillable par mot de passe (vérifié contre le hash
  BCrypt en base) **ou** par code OTP à 6 chiffres.
  ⚠️ **L'envoi SMS n'est pas encore branché** (ce sera fait en phase 4) : pour l'instant le code
  OTP s'affiche directement dans une notification à l'écran, marqué `[SIMULATION SMS]`, pour que
  le flux soit testable dès maintenant. Ne pas livrer cette simulation telle quelle en production.

## 4. Produits sanguins multiples (CGR / plaquettes / plasma)
Le stock n'est plus un simple compteur : chaque poche appartient à un **lot** (`stock_batch`)
avec une date de collecte et une DLC calculée automatiquement selon le produit :
- CGR : 42 jours
- Plaquettes : 5 jours
- Plasma : 365 jours (congelé)

Les sorties de stock consomment en **FEFO** (le lot qui expire le plus tôt part en premier),
comme dans une vraie banque du sang. L'admin voit les lots qui expirent sous 7 jours.

## 5. Notifications (email réel + SMS)
- **Email** : envoi réel via SMTP (Spring Mail). Par défaut branché sur **Mailhog**
  (`docker compose up -d` le lance aussi) : consulter les emails "envoyés" pendant les tests sur
  http://localhost:8025, sans jamais spammer une vraie boîte. Pour un vrai envoi Gmail, changer
  `spring.mail.*` dans `application.properties` (host `smtp.gmail.com`, port `587`,
  `auth=true`, `starttls.enable=true`, + un **mot de passe d'application** Gmail, pas ton mot de
  passe normal). C'est la même logique que le SMTP utilisé côté Jenkins.
- **SMS** : PAS de vraie API gratuite fiable → chaque "envoi" est tracé dans `notification_log`
  avec le statut `SIMULATED` et le contenu exact qui aurait été envoyé. Le jour où une vraie
  passerelle est branchée (Twilio, API Orange, etc.), un seul bloc de `NotificationService` est à
  remplacer, le reste du flux ne bouge pas.
- **Contacts** : table `contact` (nom/email/téléphone/catégorie), à remplacer par les vrais
  contacts le jour de la simulation. Le déclenchement d'une alerte SOS notifie automatiquement
  tous les contacts actifs, avec un message personnalisable (groupe, banque, urgence) directement
  modifiable dans l'écran "Alerte SOS" avant l'envoi.

## 6. Dashboard national avancé
- **Bannière prédictive** : "Prochaine rupture massive prévue dans X jours", calculée à partir
  d'un historique mensuel de collectes (`monthly_collection_history`). ⚠️ **Cet historique est
  synthétique** (généré pour la démo, motif de creux en mars) — à remplacer par de vraies données
  dès qu'elles existent. Simplification assumée : la détection se base sur le mois du calendrier
  grégorien, pas sur le calendrier lunaire réel du Ramadan (qui se décale chaque année).
- **Graphiques** : rendus en SVG généré côté serveur (`SvgChartService`), sans dépendance JS
  externe ni licence tierce — donc rien qui puisse casser au build.
- **Répartition par produit** et **lots proches de péremption** intégrés à la vue nationale.

## 7. Favicon / logo
Le favicon fourni (32x32) est en place (`icons/favicon-32x32.png`, réutilisé aussi comme
`favicon.ico` **provisoire** — ⚠️ c'est en réalité un PNG renommé, pas un vrai `.ico`, remplace-le
par ton vrai fichier `.ico` dans `src/main/resources/META-INF/resources/favicon.ico`). Idem pour
`icons/icon-512.png` : c'est un placeholder basse résolution en attendant ton vrai fichier 512x512
(remplace-le directement, même nom de fichier, aucune autre modif nécessaire — l'annotation
`@PWA` sur `Application.java` régénère automatiquement toutes les tailles à partir de ce fichier).
Logo aussi affiché dans le header de toutes les pages et sur l'écran de connexion. Pas encore sur
le PDF de résultats (volontairement laissé de côté, à retravailler avec le reste du PDF plus tard).

## 8. Règles de gestion donneur (âge, délai selon le sexe)
- Âge autorisé : 17 à 65 ans (`Donor.AGE_MIN` / `Donor.AGE_MAX`), affiché sur le profil.
- Délai minimum entre 2 dons : **3 mois pour les hommes, 4 mois pour les femmes** (au lieu des
  56 jours fixes de la première version - c'était une approximation à corriger, c'est fait).
- Nouveaux champs `donor.email`, `donor.birth_date`, `donor.sexe` (migration `V9`).
⚠️ Ces règles ne sont pour l'instant qu'**affichées** sur le profil donneur (avertissement si hors
tranche d'âge) - rien ne bloque encore une action ailleurs dans l'app sur cette base (ex: pas de
formulaire de création de compte qui validerait l'âge à la saisie, ce module n'existe pas encore).

## 9. Inscription donneur + confirmation par email
- Formulaire complet sur `/signup` : identité, compte, contact, historique de don facultatif,
  santé (maladies chroniques en sélection multiple + "Autre" en texte libre, traitement en cours,
  handicap/mobilité réduite).
- **Groupe sanguin facultatif à l'inscription** (peut être laissé vide, à compléter après le 1er
  don) - `blood_group` est maintenant nullable en base (migration `V10`).
- **Numéro de donneur toujours généré automatiquement** (7 chiffres aléatoires, unicité vérifiée)
  même si le champ n'était pas explicitement demandé "obligatoire" - la carte donneur/QR existante
  en dépend, donc laisser ce champ vide aurait cassé cette fonctionnalité déjà en place.
- **Confirmation par lien email** (pas par OTP - voir le message qui accompagne cette livraison
  pour le raisonnement). Le compte est créé désactivé (`app_user.enabled = false`) et n'est activé
  qu'au clic sur le lien reçu (`/confirm?token=...`, valable 48h). Spring Security bloque déjà la
  connexion tant que le compte n'est pas activé (`UserDetails.disabled`), aucun code de sécurité
  supplémentaire nécessaire pour ça.
- ⚠️ Pas encore de message d'erreur distinct pour "compte pas encore confirmé" à l'écran de login -
  Spring Security renvoie la même erreur générique que pour un mauvais mot de passe.

## 10. Mode sombre
Bouton 🌙/☀️ dans le header, bascule l'attribut `theme="dark"` sur `<html>` (mécanisme natif Lumo,
aucune dépendance ajoutée). ⚠️ Limite assumée : le choix n'est pas mémorisé - la déconnexion et la
connexion font un rechargement complet de page, qui réinitialise en mode clair.

## ⚠️ Important si tu as déjà lancé l'appli avant cette livraison
La migration `V6__notifications.sql` a été **modifiée** (les contacts de démo ont été remplacés
par tes vrais contacts). Si Flyway a déjà appliqué l'ancienne version de `V6` sur ta base, il va
refuser de redémarrer (erreur de checksum). Comme tu as déjà les bonnes données en base
manuellement, le plus simple reste `docker compose down -v && docker compose up -d` pour repartir
propre - tu l'as déjà fait plusieurs fois, ce n'est pas nouveau.

## 11. Alertes ciblées + cycle de vie
- **Consentement opt-in** : case à cocher explicite à l'inscription (`donor.alert_opt_in`,
  défaut `false` pour les nouveaux comptes - les donneurs de démo existants sont passés à `true`
  par la migration pour que le ciblage soit testable tout de suite).
- **Deux portées** au lancement d'une alerte (`AlertScope`) :
  - `CIBLEE` : groupe sanguin + zone géographique optionnelle (`target_zone`, texte libre,
    comparaison exacte insensible à la casse - pas de taxonomie de zones à ce stade).
  - `GLOBALE` : tous les donneurs compatibles et consentants, sans filtre de zone.
- **Deux canaux de diffusion distincts** (`NotificationService`) : les contacts institutionnels
  (table `contact`, ex: cellule de crise - toujours notifiés, indépendamment du ciblage) et les
  donneurs eux-mêmes (table `donor`, filtrés par compatibilité + opt-in + zone si applicable).
- **Cycle de vie** (`AlertStatus` : `ACTIVE` / `SATISFAITE` / `ANNULEE`) : l'écran "Alerte SOS"
  de la banque liste ses propres alertes avec des boutons pour les clôturer. Une fois clôturée,
  l'alerte disparaît des vues actives (donneur, admin, dashboard banque) et un message de
  clôture ("inutile de vous déplacer") est envoyé aux donneurs qui avaient été ciblés.
- ⚠️ Simplification assumée : la comparaison de zone est une égalité de chaîne exacte
  (`donor.zone` vs `alert.target_zone`), pas un rattachement à une liste de zones prédéfinie -
  une faute de frappe ("Dakar Plateau" vs "Dakar-Plateau") ferait rater le ciblage.

## 12. Suppression / anonymisation (admin uniquement)
- **Jamais de `DELETE FROM donor`** - un service dédié (`AccountDeletionService`, pas `@SQLDelete`,
  voir la justification en commentaire dans le code) anonymise : nom → "ANONYME", email/téléphone/
  adresse/contact d'urgence → `null`, antécédents effacés. **Conservés** : `id`, groupe sanguin,
  et tout l'historique de la table `donation` (toujours lié au même `donor.id`).
- Le compte de connexion lié est désactivé et son identifiant est aussi brouillé.
- Accessible uniquement depuis `/admin/donors` (onglet "Donneurs" du rôle admin), avec une
  confirmation bloquante distincte du composant `AppPopup` (une popup qui se ferme seule au bout
  de 10s serait dangereuse pour une action irréversible).
- ⚠️ Le donneur lui-même n'a **pas** de bouton "supprimer mon compte" - conforme à ce qu'on a
  validé ensemble (admin uniquement), à revoir si besoin plus tard.

## 13. PDF des résultats de don (format institutionnel)
Refonte complète de `DonationPdfService` au format demandé : en-tête République du Sénégal/CNTS
+ logo SangConnect, 2 colonnes (identité + QR / détails du don), tableau des 7 analyses (GSRH,
Hémoglobine, VIH, IST-Syphilis, Hépatites A/B/C), pied de page avec date d'éligibilité (calculée
via `DonationEligibilityRules` - donc cohérente avec le reste de l'app) et emplacement signature.
- ⚠️ **Écart assumé avec la demande initiale** : la Tension Artérielle, mentionnée dans la toute
  première description du besoin, n'apparaît plus dans le tableau - ta maquette de référence
  (plus récente et détaillée) ne la liste pas. Le champ reste en base (`donation.tension_arterielle`),
  juste plus affiché sur ce document précis.
- Nouveaux champs sur `donation` : résultats détaillés par pathologie (`ist_syphilis_result`,
  `hepatite_a_result/b/c_result`) au lieu d'un unique `hepatites_result` générique, + `volume_ml`
  (450 par défaut).
- Dessiné à la main avec PDFBox (déjà en place dans le projet) plutôt qu'avec un moteur HTML→PDF
  (Flying Saucer/WeasyPrint suggérés à l'origine) - évite une dépendance supplémentaire pour un
  gain marginal sur une mise en page qui reste raisonnablement simple.

## Déploiement gratuit — pourquoi Render, pas Vercel/Netlify/GitHub

**Vercel et Netlify ne conviennent pas à ce projet.** Ce sont des plateformes pensées pour du
statique et des fonctions serverless JS/edge (Next.js, sites statiques...). SangConnect est une
application Java Spring Boot **avec état** (sessions Vaadin, WebSocket) + une vraie base
PostgreSQL persistante — rien de tout ça n'a de sens sur Vercel/Netlify, qui ne font pas tourner
de JVM ni de conteneur long-terme.

**GitHub ne fait pas tourner d'application.** GitHub héberge le code (et GitHub Pages ne sert que
du statique) - utile pour le dépôt et une éventuelle CI, pas pour exécuter l'app.

**Render convient** : il fait tourner un conteneur Docker long-terme (Java + Vaadin marchent
très bien) et propose une base PostgreSQL managée, les deux avec un palier gratuit.
⚠️ Limites du palier gratuit à connaître avant de présenter en direct : le service web s'endort
après 15 minutes d'inactivité (le réveil prend ~30-60 secondes au premier accès après une pause),
et la base Postgres gratuite expire au bout de 90 jours si non mise à niveau.

### Étapes de déploiement (Render)
1. Pousse ce projet sur un dépôt GitHub (public ou privé).
2. Sur [render.com](https://render.com), crée un compte puis **New > Blueprint**, connecte le
   dépôt : Render détecte automatiquement `render.yaml` à la racine et crée le service web
   (Docker) **et** la base Postgres managée en un clic - tout est déjà préconfiguré dans ce
   fichier (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` viennent automatiquement
   de la base créée, pas besoin de les copier-coller à la main).
3. Après le premier déploiement, Render attribue une URL (ex: `https://sangconnect-xxxx.onrender.com`).
   Renseigne-la dans les variables d'environnement du service (`APP_BASE_URL`) - elle sert aux
   liens de confirmation d'email.
4. Renseigne les variables `SMTP_*` (host/port/username/password d'un vrai compte Gmail avec mot
   de passe d'application - voir plus haut) dans le dashboard Render pour que les emails partent
   réellement. Sans ça, l'appli démarre quand même mais les emails échoueront silencieusement
   (tracés en `FAILED` dans `notification_log`, rien ne plante).
5. Flyway applique automatiquement toutes les migrations au premier démarrage - rien à faire côté
   base de données à la main.

## Résumé des ports
| Service      | Port  |
|--------------|-------|
| Application  | 8081  |
| PostgreSQL   | 55432 côté hôte (⚠️ pas 5432 - voir note ci-dessous) |
| pgAdmin      | 8082  |
| Mailhog SMTP | 1025  |
| Mailhog UI   | 8025  |

**Pourquoi 55432 et pas 5432 ?** Le port 5432 par défaut de Postgres est très souvent déjà pris sur
une machine de dev (un PostgreSQL natif installé à côté, un ancien service qui traîne...). Un port
volontairement inhabituel (`55432`) évite toute collision. En interne (entre conteneurs, ex.
pgAdmin -> Postgres), tout continue de se faire sur le port standard 5432, seul l'accès depuis ta
machine change de port. Si tu veux te connecter avec un client externe (DBeaver, psql en ligne de
commande...), c'est donc `localhost:55432`, pas `5432`.

## 2. Créer le schéma + les données
Rien à faire manuellement : **Flyway** exécute automatiquement au démarrage de l'application les
scripts de `src/main/resources/db/migration/` :
- `V1__init_schema.sql` : tables `blood_bank`, `blood_stock`, `donor`, `alert`
- `V2__seed_data.sql` : les 8 banques + 1 donneur + 1 alerte de démonstration

## 3. Lancer l'application
```bash
mvn spring-boot:run
```
Puis ouvrir http://localhost:8080

## 4. Build de production
```bash
mvn clean package -Pproduction
java -jar target/sangconnect-1.0.0.jar
```

## Architecture
```
entity/      -> BloodBank, Donor, Alert, BloodGroup, StockLevel, UserRole
repository/  -> Spring Data JPA (BloodBankRepository, DonorRepository, AlertRepository)
service/     -> logique métier (BloodBankService, AlertService, CompatibilityService)
config/      -> RoleContext (rôle courant en session Vaadin)
views/       -> MainLayout + vues par rôle (pub/, donor/, bank/, admin/)
db/migration -> scripts Flyway (schéma + seed)
```

## Prochaines étapes suggérées (au-delà des phases 1-5 déjà codées)
1. Formulaire d'inscription donneur (actuellement les comptes se créent en SQL).
2. Vrai envoi SMS (remplacer la simulation dans `NotificationService`).
3. Vaadin Push pour un rafraîchissement temps réel entre utilisateurs connectés simultanément.
4. Vrai historique de collectes (remplacer les données synthétiques de `monthly_collection_history`).
5. Restreindre un compte "banque" à ne gérer QUE sa propre banque (actuellement il peut choisir
   n'importe quelle banque dans le ComboBox — pratique pour la démo, à verrouiller en prod).
6. Intégration Leaflet si la carte visuelle est un prérequis produit non négociable.
