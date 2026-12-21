import { Routes } from '@angular/router';
import { inviteGuard, roleGuard } from './core/guards';

// Chargement "paresseux" (loadComponent) : chaque écran est téléchargé
// seulement quand on l'ouvre.
// NB : la route s'appelle /connexion et pas /login, car /login est
// l'URL de Spring Security (redirigée par le proxy).
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'connexion' },
  {
    path: 'connexion', canActivate: [inviteGuard],
    loadComponent: () => import('./pages/connexion').then((m) => m.Connexion),
  },
  {
    path: 'admin', canActivate: [roleGuard('ADMIN')],
    children: [
      { path: '', loadComponent: () => import('./pages/admin/admin-dashboard').then((m) => m.AdminDashboard) },
      { path: 'referentiels', loadComponent: () => import('./pages/admin/admin-referentiels').then((m) => m.AdminReferentiels) },
      { path: 'stages/:id', loadComponent: () => import('./pages/admin/admin-stage').then((m) => m.AdminStage) },
    ],
  },
  {
    path: 'enseignant', canActivate: [roleGuard('ENSEIGNANT')],
    children: [
      { path: '', loadComponent: () => import('./pages/enseignant/enseignant-stages').then((m) => m.EnseignantStages) },
      { path: 'stages/:id', loadComponent: () => import('./pages/enseignant/enseignant-stage').then((m) => m.EnseignantStage) },
    ],
  },
  {
    path: 'etudiant', canActivate: [roleGuard('ETUDIANT')],
    children: [
      { path: '', loadComponent: () => import('./pages/etudiant/etudiant-stages').then((m) => m.EtudiantStages) },
      { path: 'stages/:id', loadComponent: () => import('./pages/etudiant/etudiant-stage').then((m) => m.EtudiantStage) },
    ],
  },
  { path: '**', redirectTo: 'connexion' },
];
