# Interface CSR (Angular) — Gestion des stages

Client Angular 21 qui consomme l'API REST Spring Boot (`/api/...`, voir `../API.md`).

## Prérequis
- Node.js 22 LTS (ou 20.19+ / 24+) : `node -v`
- Le backend Spring Boot démarré sur le port 8081 (`mvnw.cmd spring-boot:run`)

## Lancer
```
cd frontend-angular
npm install        (une seule fois)
npm start          (= ng serve)
```
Puis ouvrir http://localhost:4200

## Comment ça marche
- `proxy.conf.json` : en développement, Angular (port 4200) transmet `/api`, `/login` et `/logout`
  à Spring Boot (port 8081). Le navigateur croit parler à un seul serveur : pas de problème CORS,
  le cookie de session et le cookie CSRF fonctionnent.
- Connexion : `GET /api/csrf` → `POST /login` (formulaire) → `GET /api/me` (rôle).
- `core/http.interceptor.ts` : ajoute `withCredentials` et l'en-tête `X-Requested-With`,
  renvoie vers `/connexion` en cas de 401.
- `core/guards.ts` : un étudiant ne peut pas ouvrir `/admin` (confort ; la vraie sécurité est côté serveur).

## Organisation
```
src/app/
  core/       models.ts (interfaces = DTO Java), api.service.ts (appels HTTP),
              auth.service.ts, http.interceptor.ts, guards.ts, erreur.ts
  shared/     stage-entete.ts, suivi-listes.ts (réutilisés par les 3 rôles)
  pages/      connexion.ts
              admin/      admin-dashboard, admin-referentiels, admin-stage
              enseignant/ enseignant-stages, enseignant-stage
              etudiant/   etudiant-stages, etudiant-stage
```
