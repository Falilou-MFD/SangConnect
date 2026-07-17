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

## 1. Lancer PostgreSQL
```bash
docker compose up -d
```
Cela crée une base `sangconnect` (user/password : `sangconnect` / `change-me`, à changer avant
tout déploiement réel — voir `src/main/resources/application.properties`).

## 2. Créer le schéma + les données
Rien à faire manuellement : **Flyway** exécute automatiquement au démarrage de l'application les
scripts de `src/main/resources/db/migration/` :
- `V1__init_schema.sql` : tables `blood_bank`, `blood_stock`, `donor`, `alert`
- `V2__seed_data.sql` : les 8 banques + 1 donneur + 1 alerte de démonstration

## 3. Lancer l'application
```bash
mvn spring-boot:run
```
Puis ouvrir http://localhost:8081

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

## Prochaines étapes suggérées
1. Authentification réelle (Spring Security + table `users`) au lieu du sélecteur de rôle.
2. Vaadin Push pour que les stocks/alertes se rafraîchissent en direct chez tous les utilisateurs.
3. Historique des dons réel (actuellement `COLLECTED` est une constante dans `AdminDashboardView`).
4. Intégration Leaflet si la carte visuelle est un prérequis produit non négociable.
