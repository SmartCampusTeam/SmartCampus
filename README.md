# SmartCampus Professeur

## Lancement avec Docker

Depuis la racine du projet :

```bash
docker compose up --build -d
```

L’application est disponible sur <http://localhost:8085>. Compose démarre une base PostgreSQL locale dédiée au projet ; elle est indépendante des autres applications SmartCampus.

Pour arrêter les conteneurs :

```bash
docker compose down
```

La configuration locale de l’application peut également se connecter à Supabase via les variables `DB_USERNAME` et `DB_PASSWORD`.

## Préparation manuelle des salles Supabase

Le script `database/01_deduplicate_shared_rooms.sql` prépare le nettoyage des
salles de démonstration répétées dans `public.salle`. Il conserve les salles
avec les IDs 1, 2 et 3, redirige les réservations vers ces IDs, supprime les
doublons et ajoute un index unique sur le nom et le bâtiment. Des contrôles
arrêtent la transaction si les données ne correspondent plus aux résultats
examinés ou si une référence imprévue est détectée.

Ce script est manuel et n'est pas exécuté par Docker ou Spring Boot. Avant de
l'exécuter dans le SQL Editor Supabase, faire une sauvegarde et relire le
script. Ne pas le lancer si une vérification échoue. Il ne crée pas de
bâtiments manquants et ne change pas les données des bâtiments.
