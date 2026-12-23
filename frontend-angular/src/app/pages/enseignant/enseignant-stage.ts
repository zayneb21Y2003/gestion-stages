import { Component, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { messageErreur } from '../../core/erreur';
import { Reunion, SuiviStage } from '../../core/models';
import { StageEntete } from '../../shared/stage-entete';
import { SuiviListes } from '../../shared/suivi-listes';

/** Enseignant : suivi d'un stage (réunions, évaluation, observations, fin du stage). */
@Component({
  selector: 'app-enseignant-stage',
  imports: [FormsModule, RouterLink, StageEntete, SuiviListes],
  template: `
    <a class="retour" routerLink="/enseignant">← Mes stagiaires</a>
    @if (message()) { <div class="alerte ok">{{ message() }}</div> }
    @if (erreur()) { <div class="alerte erreur">{{ erreur() }}</div> }

    @if (suivi(); as s) {
      <app-stage-entete [stage]="s.stage" />

      @let observationsAutorisees = s.stage.statut === 'EN_COURS' || s.stage.statut === 'TERMINE';

      @if (s.stage.statut === 'EN_COURS') {
        <div class="carte actions">
          <button class="succes" (click)="terminer()">Terminer le stage</button>
          <span class="discret">Possible seulement si toutes les progressions sont validées.</span>
        </div>
      }

      <div class="duo">
        <!-- Réunions : seulement pour un stage EN_COURS -->
        @if (s.stage.statut === 'EN_COURS') {
          <section class="carte" id="reunion">
            <h2>{{ reunionEditee ? 'Modifier la réunion' : 'Planifier une réunion' }}</h2>
            <form class="formulaire" (ngSubmit)="enregistrerReunion()">
              <label>Date et heure <input type="datetime-local" name="dateHeure" [(ngModel)]="reunion.dateHeure" required /></label>
              <label>Objet <input name="objet" [(ngModel)]="reunion.objet" required /></label>
              <label class="pleine">Compte rendu <textarea name="compteRendu" [(ngModel)]="reunion.compteRendu"></textarea></label>
              <div class="actions">
                <button type="submit">{{ reunionEditee ? 'Enregistrer' : 'Ajouter' }}</button>
                @if (reunionEditee) { <button type="button" class="secondaire" (click)="annulerReunion()">Annuler</button> }
              </div>
            </form>
          </section>
        }

        <!-- Observations : stage EN_COURS ou TERMINE (ReglesSuiviStage.verifierObservationAutorisee) -->
        @if (observationsAutorisees) {
          <section class="carte" id="observation">
            <h2>Ajouter une observation</h2>
            <p class="discret" style="margin-top: -6px;">
              @if (cible.progressionId) { Sur l’étape « {{ titreProgression(s, cible.progressionId) }} » }
              @else if (cible.livrableId) { Sur le livrable « {{ titreLivrable(s, cible.livrableId) }} » }
              @else { Remarque générale sur le stage }
            </p>
            <form class="formulaire" (ngSubmit)="ajouterObservation()">
              <label class="pleine">Contenu <textarea name="contenu" [(ngModel)]="contenu" required></textarea></label>
              <div class="actions">
                <button type="submit">Enregistrer l’observation</button>
                @if (cible.progressionId || cible.livrableId) {
                  <button type="button" class="secondaire" (click)="cible = {}">Remarque générale</button>
                }
              </div>
            </form>
          </section>
        }
      </div>

      @if (!s.suiviAccessible) {
        <div class="carte"><p class="liste-vide">Acceptez l'encadrement pour accéder au suivi.</p></div>
      } @else {
        <app-suivi-listes [suivi]="s" mode="enseignant"
          (modifierReunion)="editerReunion($event)"
          (supprimerReunion)="supprimerReunion($event)"
          (validerProgression)="valider($event)"
          (corrigerProgression)="corriger($event)"
          (observer)="choisirCible($event)" />
      }
    } @else if (!erreur()) { <p class="discret">Chargement…</p> }
  `,
})
export class EnseignantStage {
  private api = inject(ApiService);
  id = input.required<string>();

  suivi = signal<SuiviStage | null>(null);
  message = signal('');
  erreur = signal('');

  reunion = { dateHeure: '', objet: '', compteRendu: '' };
  reunionEditee: Reunion | null = null;
  contenu = '';
  cible: { progressionId?: number; livrableId?: number } = {};

  constructor() { effect(() => this.charger()); }

  charger() {
    this.api.enseignant.stage(+this.id()).subscribe({
      next: (s) => this.suivi.set(s),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  private executer(appel: Observable<unknown>, succes: string, apres?: () => void) {
    this.message.set('');
    this.erreur.set('');
    appel.subscribe({
      next: () => { this.message.set(succes); apres?.(); this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  terminer() {
    if (!confirm('Terminer définitivement ce stage ?')) return;
    this.executer(this.api.enseignant.terminer(+this.id()), 'Stage terminé.');
  }

  /** Création ou modification selon qu'une réunion est en cours d'édition. */
  enregistrerReunion() {
    const id = +this.id();
    const appel = this.reunionEditee
      ? this.api.enseignant.modifierReunion(id, this.reunionEditee.id, this.reunion)
      : this.api.enseignant.creerReunion(id, this.reunion);
    this.executer(appel, this.reunionEditee ? 'Réunion modifiée.' : 'Réunion planifiée.',
      () => this.annulerReunion());
  }

  editerReunion(r: Reunion) {
    this.reunionEditee = r;
    // "2026-12-24T12:50:00" -> "2026-12-24T12:50" (format attendu par datetime-local)
    this.reunion = { dateHeure: r.dateHeure.slice(0, 16), objet: r.objet, compteRendu: r.compteRendu ?? '' };
    document.getElementById('reunion')?.scrollIntoView({ behavior: 'smooth' });
  }

  annulerReunion() {
    this.reunionEditee = null;
    this.reunion = { dateHeure: '', objet: '', compteRendu: '' };
  }

  supprimerReunion(rid: number) {
    if (!confirm('Supprimer cette réunion ?')) return;
    this.executer(this.api.enseignant.supprimerReunion(+this.id(), rid), 'Réunion supprimée.');
  }

  valider(pid: number) {
    this.executer(this.api.enseignant.validerProgression(+this.id(), pid), 'Progression validée.');
  }

  corriger(pid: number) {
    this.executer(this.api.enseignant.corrigerProgression(+this.id(), pid), 'Correction demandée.');
  }

  titreProgression(s: SuiviStage, id: number): string {
    return s.progressions.find((p) => p.id === id)?.titre ?? '';
  }

  titreLivrable(s: SuiviStage, id: number): string {
    return s.livrables.find((l) => l.id === id)?.titre ?? '';
  }

  choisirCible(c: { progressionId?: number; livrableId?: number }) {
    this.cible = c;
    document.getElementById('observation')?.scrollIntoView({ behavior: 'smooth' });
  }

  ajouterObservation() {
    this.executer(
      this.api.enseignant.ajouterObservation(+this.id(), { contenu: this.contenu, ...this.cible }),
      'Observation enregistrée.',
      () => { this.contenu = ''; this.cible = {}; },
    );
  }
}
