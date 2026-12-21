# API REST — Gestion des stages (partie CSR)

Base : `http://localhost:8081` · Format : JSON · Authentification : session (cookie `JSESSIONID`) · CSRF : cookie `XSRF-TOKEN` renvoyé dans l'en-tête `X-XSRF-TOKEN`.

Dates : `"2026-12-22"` (LocalDate) et `"2026-12-22T10:30:00"` (LocalDateTime).

## Authentification

| Verbe | URL | Accès | Description |
|---|---|---|---|
| GET | `/api/csrf` | public | Crée le cookie XSRF-TOKEN (à appeler avant le login) |
| POST | `/login` | public | Form-urlencoded `username`, `password` + en-tête `X-Requested-With: XMLHttpRequest` → 200 ou 401 |
| GET | `/api/me` | connecté | Utilisateur connecté et son rôle (`ADMIN`, `ENSEIGNANT`, `ETUDIANT`) |
| POST | `/logout` | connecté | Déconnexion → 204 |

## Administrateur — `/api/admin` (rôle ADMIN)

| Verbe | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/statistiques` | | `{ "TOTAL_STAGES": 4, ... }` |
| GET / POST | `/etudiants` | `EtudiantRequest` | `EtudiantDTO[]` / `EtudiantDTO` (201) |
| GET / PUT / DELETE | `/etudiants/{id}` | `EtudiantRequest` | `EtudiantDTO` / 204 |
| GET / POST | `/enseignants` | `EnseignantRequest` | |
| GET / PUT / DELETE | `/enseignants/{id}` | | |
| GET / POST | `/entreprises` | `EntrepriseRequest` | |
| GET / PUT / DELETE | `/entreprises/{id}` | | |
| GET | `/stages` | | `StageDTO[]` |
| POST | `/stages` | `StageRequest` (avec `etudiantId`) | `StageDTO` (201) |
| GET | `/stages/{id}` | | `SuiviStageDTO` (dossier complet) |
| PUT / DELETE | `/stages/{id}` | `StageRequest` | `StageDTO` / 204 |
| POST | `/stages/{id}/affecter` | `{ "enseignantId": 3 }` | `StageDTO` |
| POST | `/stages/{id}/annuler` | | `StageDTO` |
| POST | `/stages/{id}/interrompre` | | `StageDTO` |
| POST | `/stages/{id}/soutenance` | `{ "dateSoutenance": "2027-06-10T09:00:00" }` | `StageDTO` |
| POST | `/stages/{id}/soutenance/annuler` | | `StageDTO` |
| POST | `/stages/{id}/soutenance/confirmer` | | `StageDTO` |

## Enseignant — `/api/enseignant` (rôle ENSEIGNANT)

| Verbe | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/stages` | | `StageDTO[]` (stages affectés) |
| GET | `/stages/{id}` | | `SuiviStageDTO` |
| POST | `/stages/{id}/accepter` | | `StageDTO` |
| POST | `/stages/{id}/refuser` | | `StageDTO` |
| POST | `/stages/{id}/terminer` | | `StageDTO` |
| POST | `/stages/{id}/reunions` | `ReunionRequest` | `ReunionDTO` (201) |
| PUT / DELETE | `/stages/{id}/reunions/{reunionId}` | `ReunionRequest` | `ReunionDTO` / 204 |
| POST | `/stages/{id}/progressions/{pid}/valider` | | `ProgressionDTO` |
| POST | `/stages/{id}/progressions/{pid}/corriger` | | `ProgressionDTO` |
| POST | `/stages/{id}/observations` | `ObservationRequest` | `ObservationDTO` (201) |

## Étudiant — `/api/etudiant` (rôle ETUDIANT)

| Verbe | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/stages` | | `StageDTO[]` (encadrant masqué tant qu'il n'a pas accepté) |
| GET | `/stages/{id}` | | `SuiviStageDTO` |
| POST | `/stages/{id}/progressions` | `ProgressionRequest` | `ProgressionDTO` (201) |
| PUT | `/stages/{id}/progressions/{pid}` | `ProgressionRequest` | `ProgressionDTO` |
| POST | `/stages/{id}/livrables` | `LivrableRequest` | `LivrableDTO` (201) |
| PUT | `/stages/{id}/livrables/{lid}/progression/{pid}` | | `LivrableDTO` |

## Codes d'erreur

Toutes les erreurs ont la forme `ErreurDTO` :

```json
{ "status": 409, "message": "Seul un stage planifie peut etre accepte.", "date": "...", "champs": {} }
```

| Code | Cause | Exception |
|---|---|---|
| 400 | champs invalides (`champs` contient le détail), JSON illisible | `MethodArgumentNotValidException` |
| 401 | non connecté | Spring Security |
| 403 | mauvais rôle ou stage d'un autre utilisateur | `ForbiddenOperationException` |
| 404 | élément introuvable | `ResourceNotFoundException` |
| 409 | règle métier non respectée | `BusinessException` |

## Organisation du code (`com.iit.gestion_stages.api`)

- `dto/` : records `...DTO` (réponses) et `...Request` (corps reçus, avec Bean Validation).
- `controller/` : `AuthApiController`, `AdminReferentielApiController`, `AdminStageApiController`, `EnseignantApiController`, `EtudiantApiController`, `SuiviApiHelper`.
- `advice/ApiExceptionHandler` : exceptions → codes HTTP.

Les contrôleurs REST n'accèdent jamais aux repositories : ils appellent les mêmes services que les contrôleurs Thymeleaf. Les règles métier et les contrôles d'accès restent donc à un seul endroit.
