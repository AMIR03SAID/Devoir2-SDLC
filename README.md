# Registre de modèles ML – API REST (Spring Boot)

Lancer : `./mvnw spring-boot:run` (port 8080). **Supprimer le dossier `data/` avant le premier lancement** (le schéma H2 a changé). Démo : `./demo.sh` (nécessite `jq`).

## Endpoints (préfixe `/api`)
| Ressource | Endpoints |
|---|---|
| Utilisateurs | `GET, POST /users` · `GET, PATCH, DELETE /users/{id}` · `GET /users/{id}/models` · `GET /users/{id}/evaluations` |
| Modèles | `GET, POST /models` · `GET, PATCH, DELETE /models/{id}` · `GET /models/{id}/evaluations` |
| Évaluations | `GET, POST /evaluations` · `GET, DELETE /evaluations/{id}` |
| Tags | `GET /tags` · `GET /tags/{tag}/models` |

Pagination : `?page=0&limit=10` (limit <= 100), tri décroissant par date.

## Choix de conception
- **Verbes** : GET sûr et idempotent ; POST crée (201) ; PATCH = mise à jour partielle (idempotente) ; DELETE idempotent, renvoie `{"id": ...}`.
- **Relations** : sous-ressources (`/users/{id}/models`, `/models/{id}/evaluations`, `/tags/{tag}/models`).
- **email / owner non modifiables** : absents des DTO de mise à jour + `@JsonIgnoreProperties(ignoreUnknown = false)` => `400 BODY_NOT_VALID`.
- **Suppression d'un utilisateur** : cascade sur ses modèles (et leurs évaluations) et sur les évaluations qu'il a publiées. Un modèle ne peut exister sans `owner` et une évaluation sans `author` : on évite les orphelins et références cassées. Supprimer un modèle supprime ses évaluations.
- **Erreurs** (`{"error": CODE, "status", "message"}`) : `PARAMS_NOT_VALID` 400, `BODY_NOT_VALID` 400, `RESOURCE_NOT_FOUND` 404, `PATH_NOT_FOUND` 404 (405 si méthode non supportée), `SERVER_ERROR` 500.

## CI/CD (Devoir 2)
- `Dockerfile` : build multi-étapes (Maven puis JRE 21), utilisateur non-root, commit exposé via `/api/info`.
- `docker-compose.yml` : API + PostgreSQL (volume `pgdata`). Variables : `IMAGE`, `IMAGE_TAG`, `POSTGRES_PASSWORD` (jamais dans le dépôt).
- `.github/workflows/ci-cd.yml` : build+tests -> image poussée sur GHCR (tags `<sha du commit>` et `latest`) -> déploiement Compose sur un runner auto-hébergé.
- Secret à créer : `POSTGRES_PASSWORD` (Settings > Secrets and variables > Actions). Le registre utilise le `GITHUB_TOKEN` automatique.
- Test local : copier `.env.example` en `.env`, puis `docker compose up -d`.
