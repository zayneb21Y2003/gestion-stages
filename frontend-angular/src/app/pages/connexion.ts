import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { Logo } from '../shared/logo';
import { PORTABLE, SCENE_ADMIN, SCENE_ENSEIGNANT, SCENE_ETUDIANT } from '../shared/scenes';

interface Profil {
  cle: 'admin' | 'enseignant' | 'etudiant';
  titre: string;
  texte: string;
  icone: SafeHtml;
  couleur: 'violet' | 'vert';
  scene: SafeHtml;
}

/**
 * Page de connexion : vitrine des trois profils + formulaire.
 * Les scènes sont des illustrations SVG. Pour utiliser de vraies photos,
 * déposer public/images/admin.jpg, enseignant.jpg et etudiant.jpg :
 * elles remplacent automatiquement les illustrations.
 */
@Component({
  selector: 'app-connexion',
  imports: [FormsModule, Logo],
  styles: [`
    :host { display: grid; grid-template-columns: 1.5fr 1fr; min-height: 100vh; background: #fff; }

    /* ---------- Vitrine ---------- */
    .vitrine { position: relative; overflow: hidden; padding: 48px 48px 40px; background: #fbfaff; }
    .vitrine h1 { font-size: clamp(2rem, 3vw, 2.8rem); max-width: 17ch; position: relative; z-index: 2; }
    .vitrine > p { color: var(--graphite); max-width: 46ch; margin: 12px 0 0; position: relative; z-index: 2; font-size: 1.05rem; }

    /* formes décoratives */
    .losange { position: absolute; border-radius: 34px; transform: rotate(45deg); z-index: 0; }
    .losange.violet { width: 230px; height: 230px; background: var(--violet); left: -90px; top: 470px; }
    .losange.vert { width: 170px; height: 170px; background: var(--anis); right: -70px; top: 300px; opacity: .85; }
    .points { position: absolute; width: 110px; height: 90px; z-index: 0;
      background-image: radial-gradient(var(--violet) 2.2px, transparent 2.6px); background-size: 18px 18px; opacity: .55; }
    .points.bas { left: 26px; bottom: 34px; }
    .points.haut { right: 70px; top: 46px; }
    .plus { position: absolute; right: 44px; top: 150px; color: var(--violet); font-size: 2.4rem; font-weight: 300; line-height: 1; z-index: 0; }
    .hachures { position: absolute; right: 40px; bottom: 40px; width: 80px; height: 50px; z-index: 0;
      background: repeating-linear-gradient(-45deg, var(--anis) 0 3px, transparent 3px 10px); }

    .profils { position: relative; z-index: 1; display: grid; grid-template-columns: repeat(3, 1fr); gap: 22px; margin-top: 48px; align-items: start; }
    .profil { background: #fff; border-radius: 22px; padding: 18px 18px 0; box-shadow: 0 18px 40px -22px rgba(42,30,110,.45); overflow: hidden; }
    .profil:nth-child(2) { margin-top: -28px; }
    .profil header { display: flex; gap: 12px; align-items: center; margin-bottom: 14px; }
    .pastille { flex: none; width: 46px; height: 46px; border-radius: 50%; display: grid; place-items: center; color: #fff; }
    .pastille.violet { background: var(--violet); }
    .pastille.vert { background: var(--anis-fonce); }
    :host ::ng-deep .pastille svg { width: 22px; height: 22px; display: block; color: #fff; }
    .profil strong { display: block; font-family: var(--titre); font-size: 1.08rem; color: var(--violet-fonce); line-height: 1.15; }
    .profil span { font-size: .88rem; color: var(--graphite); }
    .scene { margin: 0 -18px; aspect-ratio: 240 / 170; }
    .scene img { width: 100%; height: 100%; object-fit: cover; display: block; }
    .scene img[hidden] { display: none; }
    :host ::ng-deep .scene svg { display: block; width: 100%; height: auto; }

    .portable { position: relative; z-index: 2; width: min(470px, 78%); margin: -34px auto 0; filter: drop-shadow(0 24px 30px rgba(42,30,110,.28)); }
    :host ::ng-deep .portable svg { display: block; width: 100%; height: auto; }

    /* ---------- Formulaire ---------- */
    .acces { display: flex; align-items: center; justify-content: center; padding: 40px 32px; }
    .boite { width: 100%; max-width: 380px; }
    .boite .marque { display: flex; gap: 12px; align-items: center; margin-bottom: 40px; }
    .boite .marque strong { font-family: var(--titre); font-size: 1.15rem; display: block; line-height: 1.1; color: var(--violet-fonce); }
    .boite .marque span { color: var(--graphite); font-size: .85rem; }
    .boite h2 { font-size: 1.9rem; margin-bottom: 8px; color: var(--violet-fonce); }
    .boite > p { color: var(--graphite); margin: 0 0 28px; }
    form { display: grid; gap: 16px; }
    input { padding: 12px 14px; border-radius: 10px; }
    button[type=submit] { padding: 13px; font-size: 1rem; margin-top: 8px; border-radius: 10px; }

    @media (max-width: 1100px) {
      :host { grid-template-columns: 1fr; }
      .vitrine { padding: 32px 20px; }
      .profils { grid-template-columns: 1fr 1fr; }
      .profil:nth-child(2) { margin-top: 0; }
      .profil:nth-child(3) { display: none; }
    }
    @media (max-width: 560px) {
      .profils { grid-template-columns: 1fr; }
      .profil:nth-child(2) { display: none; }
      .portable { width: 100%; margin-top: 16px; }
    }
  `],
  template: `
    <section class="vitrine">
      <span class="losange violet"></span>
      <span class="losange vert"></span>
      <span class="points haut"></span>
      <span class="points bas"></span>
      <span class="plus" aria-hidden="true">+</span>
      <span class="hachures"></span>

      <h1>Tous les stages de l'institut, suivis au même endroit</h1>
      <p>L'administration organise, les encadrants accompagnent, les étudiants avancent étape par étape.</p>

      <div class="profils">
        @for (p of profils; track p.cle) {
          <article class="profil">
            <header>
              <span class="pastille {{ p.couleur }}" [innerHTML]="p.icone"></span>
              <div><strong>{{ p.titre }}</strong><span>{{ p.texte }}</span></div>
            </header>
            <div class="scene">
              <img [src]="'images/' + p.cle + '.jpg'" alt="" [hidden]="!photos()[p.cle]" (load)="photoChargee(p.cle)" />
              @if (!photos()[p.cle]) { <div [innerHTML]="p.scene"></div> }
            </div>
          </article>
        }
      </div>

      <div class="portable" [innerHTML]="portable"></div>
    </section>

    <section class="acces">
      <div class="boite">
        <div class="marque">
          <app-logo [taille]="42" />
          <div><strong>Carnet de stage</strong><span>Institut International de Technologie</span></div>
        </div>

        <h2>Connexion</h2>
        <p>Utilisez votre compte de l'institut. Votre espace s'ouvre selon votre profil.</p>

        @if (erreur()) { <div class="alerte erreur" role="alert">{{ erreur() }}</div> }

        <form (ngSubmit)="connecter()">
          <label>Adresse email
            <input type="email" name="email" [(ngModel)]="email" required autocomplete="username" placeholder="prenom.nom@iit.tn" />
          </label>
          <label>Mot de passe
            <input type="password" name="motDePasse" [(ngModel)]="motDePasse" required autocomplete="current-password" />
          </label>
          <button type="submit" [disabled]="enCours() || !email || !motDePasse">
            {{ enCours() ? 'Connexion en cours…' : 'Se connecter' }}
          </button>
        </form>
      </div>
    </section>
  `,
})
export class Connexion {
  private auth = inject(AuthService);
  private router = inject(Router);
  private sanitizer = inject(DomSanitizer);

  email = '';
  motDePasse = '';
  enCours = signal(false);
  erreur = signal('');
  photos = signal<Record<string, boolean>>({ admin: false, enseignant: false, etudiant: false });

  // SVG écrits par nous (pas de contenu utilisateur) : on peut les marquer comme sûrs.
  private sur = (svg: string) => this.sanitizer.bypassSecurityTrustHtml(svg);
  portable = this.sur(PORTABLE);

  profils: Profil[] = [
    { cle: 'admin', titre: 'Administration', texte: 'Organise les stages', couleur: 'violet', scene: this.sur(SCENE_ADMIN),
      icone: this.sur(`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><rect x="4" y="3" width="16" height="18" rx="2"/><path d="M9 7h6M9 11h6M9 15h3"/></svg>`) },
    { cle: 'enseignant', titre: 'Enseignants', texte: 'Encadrent et évaluent', couleur: 'vert', scene: this.sur(SCENE_ENSEIGNANT),
      icone: this.sur(`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><rect x="3" y="4" width="18" height="12" rx="2"/><path d="M7 20h10M12 16v4M7 12l3-3 2 2 4-4"/></svg>`) },
    { cle: 'etudiant', titre: 'Étudiants', texte: 'Suivent leur progression', couleur: 'violet', scene: this.sur(SCENE_ETUDIANT),
      icone: this.sur(`<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 9l10-5 10 5-10 5z"/><path d="M6 11v5c3 2 9 2 12 0v-5"/></svg>`) },
  ];

  photoChargee(cle: string) {
    this.photos.update((p) => ({ ...p, [cle]: true }));
  }

  connecter() {
    this.enCours.set(true);
    this.erreur.set('');
    this.auth.connexion(this.email, this.motDePasse).subscribe({
      next: (u) => {
        this.enCours.set(false);
        if (u) this.router.navigateByUrl(this.auth.accueil(u.role));
        else this.erreur.set('Connexion impossible. Réessayez.');
      },
      error: (e) => {
        this.enCours.set(false);
        this.erreur.set(e.status === 401 ? 'Email ou mot de passe incorrect.'
          : e.status === 0 ? 'Le serveur ne répond pas. Vérifiez que Spring Boot est démarré.'
          : `Erreur ${e.status}.`);
      },
    });
  }
}
