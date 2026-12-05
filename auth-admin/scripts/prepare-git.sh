#!/usr/bin/env bash
set -euo pipefail
src="$(cd "$(dirname "$0")/.." && pwd)"
old="$HOME/Desktop/Desktop/SmartCampusAuth"
branch='feature/SE-20-login'
dest="$HOME/Desktop/SmartCampus-Publication-AuthAdmin"
if [[ -e "$dest" ]]; then echo "Le dossier $dest existe deja : ne pas ecraser."; exit 1; fi
remote="$(git -C "$old" remote get-url origin)"
git clone --branch "$branch" --single-branch "$remote" "$dest"
cd "$dest"
if [[ -e auth-admin ]]; then echo 'auth-admin existe deja : comparer avant toute modification.'; exit 1; fi
mkdir auth-admin
# Copier uniquement les sources et les fichiers utiles, jamais les secrets ni les builds.
for item in src scripts database .mvn .gitignore .dockerignore .gitattributes pom.xml mvnw mvnw.cmd Dockerfile.authadmin compose.authadmin.yaml compose.postgres.yaml compose.full-postgres.yaml Jenkinsfile.authadmin Jenkinsfile.integration README_POSTGRES.md; do
  cp -R "$src/$item" auth-admin/
done
mkdir auth-admin/frontend
for item in src index.html package.json vite.config.js Dockerfile nginx.conf .gitignore .dockerignore; do
  cp -R "$src/frontend/$item" auth-admin/frontend/
done
if [[ -f "$src/frontend/package-lock.json" ]]; then cp "$src/frontend/package-lock.json" auth-admin/frontend/; fi
# Build files are intentionally not copied.
git add -- auth-admin
git status --short
git diff --cached --stat
printf '\nDossier a ouvrir : %s\nVerifier git diff --cached avant le commit et le push.\n' "$dest"
