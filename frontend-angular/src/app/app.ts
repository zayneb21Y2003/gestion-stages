import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { Logo } from './shared/logo';

/** Composant racine : barre latérale (si connecté) + zone où s'affichent les pages. */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Logo],
  template: `
    @if (auth.utilisateur(); as u) {
      <div class="app">
        <aside class="cote">
          <div class="marque">
            <app-logo />
            <div><strong>Carnet de stage</strong><span>IIT Sfax</span></div>
          </div>
          <nav aria-label="Navigation principale">
            @switch (u.role) {
              @case ('ADMIN') {
                <a routerLink="/admin" routerLinkActive="actif" [routerLinkActiveOptions]="{ exact: true }">Stages</a>
                <a routerLink="/admin/referentiels" routerLinkActive="actif">Référentiels</a>
              }
              @case ('ENSEIGNANT') { <a routerLink="/enseignant" routerLinkActive="actif">Mes stagiaires</a> }
              @case ('ETUDIANT') { <a routerLink="/etudiant" routerLinkActive="actif">Mon stage</a> }
            }
          </nav>
          <div class="moi">
            <b>{{ u.prenom }} {{ u.nom }}</b>
            <small>{{ libelleRole[u.role] }}</small>
            <button (click)="deconnecter()">Se déconnecter</button>
          </div>
        </aside>
        <main><router-outlet /></main>
      </div>
    } @else {
      <router-outlet />
    }
  `,
})
export class App {
  protected auth = inject(AuthService);
  private router = inject(Router);

  libelleRole = { ADMIN: 'Administration pédagogique', ENSEIGNANT: 'Enseignant encadrant', ETUDIANT: 'Étudiant stagiaire' };

  deconnecter() {
    this.auth.deconnexion().subscribe(() => this.router.navigate(['/connexion']));
  }
}
