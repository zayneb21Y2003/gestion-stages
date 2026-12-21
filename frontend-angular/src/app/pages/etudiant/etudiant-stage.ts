import { Component, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { messageErreur } from '../../core/erreur';
import { Progression, SuiviStage } from '../../core/models';
import { StageEntete } from '../../shared/stage-entete';
import { SuiviListes } from '../../shared/suivi-listes';

/** Étudiant : détail d'un stage, déclarer / modifier une progression, déposer un livrable. */
@Component({
  selector: 'app-etudiant-stage',
  imports: [FormsModule, RouterLink, StageEntete, SuiviListes],
  template: `
    <a class="retour" routerLink="/etudiant">← Mes stages</a>
    @if (message()) { <div class="alerte ok">{{ message() }}</div> }
    @if (erreur()) { <div class="alerte erreur">{{ erreur() }}</div> }

    @if (suivi(); as s) {
      <app-stage-entete [stage]="s.stage" />

      @if (!s.suiviAccessible) {
        <div class="carte"><p class="liste-vide">Le suivi sera disponible quand votre encadrant aura accepté le stage.</p></div>
      } @else {
        @if (s.stage.statut === 'EN_COURS') {
          <div class="duo">
          <!-- Déclarer ou modifier une progression -->
          <section class="carte">
            <h2>{{ progressionEditee ? 'Modifier l’étape' : 'Déclarer une étape' }}</h2>
            <form class="formulaire" (ngSubmit)="enregistrerProgression()">
              <label>Titre <input name="titre" [(ngModel)]="progression.titre" required /></label>
              <label class="pleine">Description
                <textarea name="description" [(ngModel)]="progression.description" required></textarea>
              </label>
              <div class="actions">
                <button type="submit">{{ progressionEditee ? 'Enregistrer' : 'Déclarer' }}</button>
                @if (progressionEditee) { <button type="button" class="secondaire" (click)="annulerEdition()">Annuler</button> }
              </div>
            </form>
          </section>

          <!-- Déposer un livrable -->
          <section class="carte">
            <h2>Déposer un livrable</h2>
            <form class="formulaire" (ngSubmit)="deposer()">
              <label>Titre <input name="ltitre" [(ngModel)]="livrable.titre" required /></label>
              <label>Lien (GitHub, Drive…) <input name="lien" [(ngModel)]="livrable.lien" placeholder="https://…" /></label>
              <label>Progression
                <select name="progressionId" [(ngModel)]="livrable.progressionId">
                  <option [ngValue]="null">— Livrable général —</option>
                  @for (p of s.progressions; track p.id) {
                    @if (p.statut !== 'VALIDEE') { <option [ngValue]="p.id">{{ p.titre }}</option> }
                  }
                </select>
              </label>
              <label class="pleine">Description <textarea name="ldesc" [(ngModel)]="livrable.description"></textarea></label>
              <div><button type="submit">Déposer</button></div>
            </form>
          </section>
          </div>
        }

        <app-suivi-listes [suivi]="s" mode="etudiant"
          (modifierProgression)="editer($event)"
          (associer)="associer($event)" />
      }
    } @else if (!erreur()) { <p class="discret">Chargement…</p> }
  `,
})
export class EtudiantStage {
  private api = inject(ApiService);

  /** :id de l'URL (grâce à withComponentInputBinding). */
  id = input.required<string>();

  suivi = signal<SuiviStage | null>(null);
  message = signal('');
  erreur = signal('');

  progression = { titre: '', description: '' };
  progressionEditee: Progression | null = null;
  livrable: { titre: string; description: string; lien: string; progressionId: number | null } =
    { titre: '', description: '', lien: '', progressionId: null };

  constructor() {
    // Recharger dès que l'id de l'URL change
    effect(() => this.charger());
  }

  charger() {
    this.api.etudiant.stage(+this.id()).subscribe({
      next: (s) => this.suivi.set(s),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  /** Lance un appel, affiche le résultat puis recharge le dossier. */
  private executer(appel: Observable<unknown>, succes: string, apres?: () => void) {
    this.message.set('');
    this.erreur.set('');
    appel.subscribe({
      next: () => { this.message.set(succes); apres?.(); this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  enregistrerProgression() {
    const id = +this.id();
    const appel = this.progressionEditee
      ? this.api.etudiant.modifier(id, this.progressionEditee.id, this.progression)
      : this.api.etudiant.declarer(id, this.progression);
    this.executer(appel, this.progressionEditee ? 'Progression modifiée.' : 'Progression déclarée.',
      () => this.annulerEdition());
  }

  editer(p: Progression) {
    this.progressionEditee = p;
    this.progression = { titre: p.titre, description: p.description };
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  annulerEdition() {
    this.progressionEditee = null;
    this.progression = { titre: '', description: '' };
  }

  deposer() {
    this.executer(this.api.etudiant.deposer(+this.id(), this.livrable), 'Livrable déposé.',
      () => (this.livrable = { titre: '', description: '', lien: '', progressionId: null }));
  }

  associer(e: { livrableId: number; progressionId: number }) {
    this.executer(this.api.etudiant.associer(+this.id(), e.livrableId, e.progressionId),
      'Livrable associé à la progression.');
  }
}
