# Benali Care - Appointment Management System

**Repository:** [github.com/Youssef-890/benali-care](https://github.com/Youssef-890/benali-care)

Projet Spring Boot multi-modules:
- `backend` (API REST JSON, port **8083**)
- `frontend` (Thymeleaf + Bootstrap + Spring Security, port **8084**)

## Prérequis
- Java **17+** (JDK recommandé ; Java 23 fonctionne aussi avec ce projet)
- **Maven** : utiliser le wrapper à la racine (`mvnw.cmd` sous Windows) — pas besoin d’installer Maven globalement
- **MySQL** (service Windows, XAMPP, WAMP, etc.) — **sauf** si vous lancez le backend avec le profil **`dev`** (base H2 en mémoire, voir ci-dessous)

## Base de données
Créer la base:
- Nom: `benali_clinic`
- Encodage: `utf8mb4_general_ci`

Si tu ne l’as pas encore créée dans phpMyAdmin, l’URL JDBC inclut désormais **`createDatabaseIfNotExist=true`** : MySQL crée la base au premier démarrage du backend (à condition que le serveur MySQL soit bien démarré).

La config MySQL est dans `backend/src/main/resources/application.properties`.

### XAMPP (Windows)
1. Ouvrir **XAMPP Control Panel** et cliquer **Start** sur la ligne **MySQL** (port **3306** par défaut).
2. Compte par défaut XAMPP : utilisateur **`root`**, mot de passe **vide** — déjà aligné avec `application.properties`.
3. La base **`benali_clinic`** peut être créée à la main dans **http://localhost/phpMyAdmin** (utf8mb4), ou laissée au premier lancement du backend grâce à `createDatabaseIfNotExist=true`.
4. Lancer le backend **sans** le profil `dev` : `mvnw.cmd -pl backend spring-boot:run` (sous PowerShell : `.\mvnw.cmd ...`).

## Lancement
1. **Soit** démarrer **MySQL**, **soit** utiliser le profil **`dev`** (H2, sans MySQL) — voir l’étape 2.
2. Dans un terminal, à la **racine du projet** (là où se trouve `mvnw.cmd`), lancer le **backend** (port **8083**) :
   - Avec **MySQL** : `mvnw.cmd -pl backend spring-boot:run`
   - **Sans MySQL** (H2 en mémoire, données perdues à l’arrêt) : `mvnw.cmd -pl backend spring-boot:run -Dspring-boot.run.profiles=dev`  
     Console H2 (optionnelle) : **http://localhost:8083/h2-console** (JDBC URL affichée dans `application-dev.properties`, utilisateur `sa`, mot de passe vide).
   - Si vous êtes dans **cmd.exe** sur `C:` : `cd /d "chemin\vers\le\projet"` puis la commande ci-dessus.
3. Dans un **second** terminal, lancer le **frontend** (port **8084**) :
   - `mvnw.cmd -pl frontend spring-boot:run`
4. Ouvrir **http://localhost:8084** dans le navigateur.

**Comptes de démonstration** (définis dans `SecurityConfig`) :
- Administrateur : `admin` / `admin123`
- Secrétaire : `secretaire` / `secret123`

Tant que le backend n’est pas démarré, les pages qui appellent l’API peuvent afficher un message d’erreur ou une liste vide (normal tant que `localhost:8083` ne répond pas).

**Recommandation JDK:** le projet cible Java 17. Avec un JDK plus récent, gardez une version à jour de Lombok (déjà fixée dans le `pom.xml` parent).

## Endpoints API
Préfixe: `/api`
- `/specialties`
- `/doctors`
- `/appointments`
- Filtres RDV:
  - `/appointments/date?date=YYYY-MM-DD`
  - `/appointments/status/{status}`
  - `/appointments/search?name=...`

Règles métier implémentées:
- RDV dans le passé interdit
- Conflit médecin même créneau -> 409
- Modification d'un RDV DONE/CANCELLED interdite
- Suppression médecin avec RDV interdite (409)
- Suppression spécialité avec médecins interdite (409)
- Transition de statut: SCHEDULED -> DONE/CANCELLED uniquement

## Postman
Collection exportée: `Benali-Clinic-API.postman_collection.json`

## Pages web
- `/` tableau de bord
- `/doctors` liste + ajout
- `/appointments` liste + filtres + ajout + modification de statut
- `/specialties` liste + ajout

## Diagramme simplifié
Voir `CLASS_DIAGRAM.md`.

---

## Avant d’envoyer le dossier au professeur (ZIP / remise)

1. **Compiler une dernière fois** à la racine : `mvnw.cmd -q -DskipTests compile` — doit se terminer sans erreur.
2. **Optionnel — alléger le ZIP** : vous pouvez supprimer les dossiers **`backend/target`** et **`frontend/target`** (fichiers générés ; ils seront recréés au prochain `compile` ou `spring-boot:run`).
3. **Inclure** : tout le dossier source (`backend/src`, `frontend/src`), les `pom.xml`, **`mvnw.cmd`** + fichiers du wrapper Maven (`mvnw`, `.mvn/` si présents), **`README.md`**, `CLASS_DIAGRAM.md`, `Benali-Clinic-API.postman_collection.json` si vous l’utilisez.
4. **Configurer MySQL** : le professeur doit adapter `backend/src/main/resources/application.properties` (utilisateur `root`, mot de passe, port MySQL) selon sa machine.
5. **Sécurité** : les mots de passe dans `application.properties` et les comptes de démo sont **pour la démonstration** uniquement ; préciser que ce n’est pas une configuration de production.
