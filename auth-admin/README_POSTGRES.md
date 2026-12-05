# SmartCampus – module individuel Auth/Admin

Cette version conserve le design ENSA et l'authentification. Les réservations ne sont plus stockées dans une Map : elles utilisent les tables users, salle et reservation. Les trois comptes de démonstration sont créés uniquement avec le profil local-demo. L'administrateur peut créer une réservation en attente, la confirmer ou la refuser. Le service vérifie la capacité, le créneau futur à la création et les chevauchements avec les réservations approuvées (verrou de salle en transaction). Les demandes concurrentes en attente restent possibles. Pas encore de contrôle des emplois du temps collectifs, ni de migration des étudiants existants.

## 1. Valider et démarrer en PostgreSQL local (Git Bash, Docker Desktop actif)
Depuis la racine, ouvrir un terminal :

```bash
mvn clean test
export DB_PASSWORD='PgLocalDemo-2026!'
export SMARTCAMPUS_DEMO_PASSWORD='LocalDemo-2026!'
docker compose -p sc-auth-db -f compose.postgres.yaml up -d --wait
export DB_URL='jdbc:postgresql://127.0.0.1:5433/smartcampus?currentSchema=smartcampus_authadmin'
export DB_USERNAME=smartcampus
export SPRING_PROFILES_ACTIVE=postgres,local-demo
mvn spring-boot:run
```

Le script SQL est appliqué uniquement à l'initialisation du volume Docker. La base persiste après arrêt/redémarrage. Ne pas lancer `down -v` sauf si tu veux explicitement supprimer cette base de test. Pour la démonstration H2, utiliser seulement `SPRING_PROFILES_ACTIVE=local-demo`.

Second terminal : `cd frontend && npm install && npm run dev -- --port 5174`. Ouvrir http://localhost:5174 ; admin@smartcampus.local / LocalDemo-2026!. Les comptes enseignant et etudiant utilisent également le mot de passe de démonstration.

Troisième terminal à la racine : `export SMARTCAMPUS_DEMO_PASSWORD='LocalDemo-2026!'`; `node scripts/test-api.mjs`. Exécuter sur une base de démonstration fraîche uniquement (le script crée/modifie des données et suppose deux demandes en attente). Tester la persistance en redémarrant Spring Boot puis en consultant la réservation créée. Pour voir le schéma et les lignes sans les hashes :

```bash
docker compose -p sc-auth-db -f compose.postgres.yaml exec db psql -U smartcampus -d smartcampus -c 'SELECT id, email, role, active FROM smartcampus_authadmin.users;'
docker compose -p sc-auth-db -f compose.postgres.yaml exec db psql -U smartcampus -d smartcampus -c 'SELECT id, demandeur_id, salle_id, statut FROM smartcampus_authadmin.reservation;'
```

## 2. Supabase individuel (facultatif, après tests locaux)
Utiliser un projet de test personnel et non celui partagé. Exécuter database/01_schema.sql une seule fois dans SQL Editor. Le script utilise un schéma dédié, ne touche pas public et n'accorde pas d'accès à PUBLIC. Ne pas exposer ce schéma dans la Data API. Prendre les paramètres de connexion PostgreSQL dans Connect (Session pooler, si nécessaire pour IPv4), utiliser un compte dédié de droits limités si disponible. Dans Git Bash définir DB_URL=jdbc:postgresql://HOTE:PORT/postgres?sslmode=require&currentSchema=smartcampus_authadmin, DB_USERNAME selon le tableau de bord et saisir DB_PASSWORD avec `read -s -p 'Mot de passe DB : ' DB_PASSWORD; echo; export DB_PASSWORD`. Garder ces valeurs hors de Git. Pour TLS avec authentification du serveur, configurer sslmode=verify-full et le certificat adapté. `SPRING_PROFILES_ACTIVE=postgres,local-demo` uniquement sur une base de démonstration personnelle ; local-demo crée des comptes fictifs. Ne jamais appliquer le script ou lancer ce profil sur une base collective sans accord. Le profil postgres valide le schéma, ne le crée ni ne le supprime.

## 3. Git : publier sans écraser les collègues
Générer d'abord le package-lock.json via npm install. Depuis la racine de cette nouvelle version, exécuter `bash scripts/prepare-git.sh`. Le script clone une copie neuve du dépôt distant de l'ancien dossier, récupère feature/SE-20-login, crée un sous-dossier auth-admin et prépare uniquement celui-ci dans l'index. Il refuse de remplacer un dossier auth-admin existant. Il ne fait ni commit ni push. Lire les résultats puis se placer dans le clone indiqué, vérifier git status et git diff --cached avant commit/push. Ne pas merger main. Si auth-admin existe déjà, comparer les fichiers manuellement avant de remplacer quoi que ce soit.

## 4. Docker complet et CI
Depuis la racine, avec DB_PASSWORD et SMARTCAMPUS_DEMO_PASSWORD exportés : `docker compose -p sc-auth-full -f compose.full-postgres.yaml up -d --build`. Ouvrir http://localhost:8083 après démarrage des deux services. Ce stack possède son propre volume indépendant de sc-auth-db. `docker compose -p sc-auth-full -f compose.full-postgres.yaml ps` et `logs backend` pour diagnostiquer. Le Jenkinsfile.authadmin (racine individuelle) et le Jenkinsfile.integration (publication sous auth-admin) automatisent Maven + build React sur un agent Linux équipé de Java 21, Node et npm. Configurer le job SCM sur feature/SE-20-login, script path auth-admin/Jenkinsfile.integration, puis Build Now. Ne pas confondre préparation de pipeline et exécution réussie.

## 5. À l'intégration collective
Valider les noms des champs, les types, les statuts, la stratégie de mot de passe, la migration de etudiant vers users, les règles de validation et la vérification des séances. Remplacer ou fusionner ReservationService avec celui de l'équipe ; ne pas dupliquer les services. Garder une identité, une sécurité et un frontend communs. La règle choisie pour la démo est PENDING à la création même pour ADMIN, suivie d'une validation explicite. La base de l'équipe n'a pas été modifiée. 
