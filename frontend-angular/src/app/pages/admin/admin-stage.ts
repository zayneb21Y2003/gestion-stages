import { Component, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { messageErreur } from '../../core/erreur';
import { Enseignant, Entreprise, StageRequest, SuiviStage } from '../../core/models';
import { StageEntete } from '../../shared/stage-entete';
import { SuiviListes } from '../../shared/suivi-listes';

/** Administrateur : détail d'un stage, affectation, cycle de vie et soutenance. */
@Component({
  selector: 'app-admin-stage',
  imports: [FormsModule, RouterLink, StageEntete, SuiviListes],
  template: `
    <a class="retour" routerLink="/admin">← Tous les stages</a>
    @if (message()) { <div class="alerte ok">{{ message() }}</div> }
    @if (erreur()) { <div class="alerte erreur">{{ erreur() }}</div> }

    @if (suivi(); as s) {
      <app-stage-entete [stage]="s.stage" />

      @if (s.stage.statut === 'PLANIFIE' || s.stage.statut === 'EN_COURS') {
        <section class="carte">
          <div class="actions" style="justify-content: space-between;">
            <h2 style="margin: 0;">Informations du stage</h2>
            <button class="secondaire" (click)="basculerEdition()">{{ edition ? 'Fermer' : 'Modifier' }}</button>
          </div>
          @if (edition) {
            <form class="formulaire" (ngSubmit)="enregistrerStage()" style="margin-top: 14px;">
              <label>Sujet <input name="sujet" [(ngModel)]="modif.sujet" required /></label>
              <label>Entreprise
                <select name="entrepriseId" [(ngModel)]="modif.entrepriseId" required>
                  @for (e of entreprises(); track e.id) { <option [ngValue]="e.id">{{ e.nom }}</option> }
                </select>
              </label>
              <label>Début <input type="date" name="dateDebut" [(ngModel)]="modif.dateDebut" required /></label>
              <label>Fin <input type="date" name="dateFin" [(ngModel)]="modif.dateFin" required /></label>
              <label class="pleine">Description <textarea name="description" [(ngModel)]="modif.description"></textarea></label>
              <div><button type="submit">Enregistrer</button></div>
            </form>
          }
        </section>
      }

      <section class="carte">
        <h2>Actions</h2>

        <!-- Affectation : seulement si aucun encadrant n'est proposé
             (StageServiceImpl.affecterEncadrant refuse sinon) -->
        @if (s.stage.statut === 'PLANIFIE' && s.stage.encadrant) {
          <p style="margin: 0 0 12px;">
            Encadrant proposé : <strong>{{ s.stage.encadrant.prenom }} {{ s.stage.encadrant.nom }}</strong>
            — <span class="badge PLANIFIE">En attente de sa décision</span>
          </p>
        }
        @if (s.stage.statut === 'PLANIFIE' && !s.stage.encadrant) {
          <div class="actions" style="margin-bottom: 12px;">
            <label style="flex-direction: row; align-items: center; gap: 8px;">
              Proposer un encadrant
              <select name="ens" [(ngModel)]="enseignantId">
                <option [ngValue]="null">— choisir —</option>
                @for (e of enseignants(); track e.id) { <option [ngValue]="e.id">{{ e.prenom }} {{ e.nom }} ({{ e.specialite }})</option> }
              </select>
            </label>
            <button [disabled]="!enseignantId" (click)="affecter()">Affecter</button>
          </div>
        }

        <div class="actions">
          @if (s.stage.statut === 'PLANIFIE') {
            <button class="danger" (click)="action('annuler')">Annuler le stage</button>
          }
          <!-- Suppression : PLANIFIE ou ANNULE ; le serveur vérifie l'absence de suivi et de soutenance -->
          @if (s.stage.statut === 'PLANIFIE' || s.stage.statut === 'ANNULE') {
            <button class="danger" (click)="supprimer()">Supprimer le stage</button>
          }
          @if (s.stage.statut === 'EN_COURS') {
            <button class="danger" (click)="action('interrompre')">Interrompre le stage</button>
          }
        </div>

        @if (s.stage.statut === 'TERMINE') {
          <h2 style="margin-top: 16px;">Soutenance</h2>
          <div class="actions">
            @if (s.stage.statutSoutenance !== 'REALISEE') {
              <input type="datetime-local" [(ngModel)]="dateSoutenance" />
              <button [disabled]="!dateSoutenance" (click)="programmer()">
                {{ s.stage.statutSoutenance === 'PLANIFIEE' ? 'Reprogrammer' : 'Programmer' }}
              </button>
            }
            @if (s.stage.statutSoutenance === 'PLANIFIEE') {
              <button class="secondaire" (click)="action('annulerSoutenance')">Annuler la soutenance</button>
              <button class="succes" (click)="action('confirmerSoutenance')">Confirmer (réalisée)</button>
            }
          </div>
        }
        @if (s.stage.statut === 'ANNULE') {
          <p class="discret">Ce stage est annulé : seule la suppression reste possible, s’il n’a ni suivi ni soutenance.</p>
        }
        @if (s.stage.statut === 'INTERROMPU') {
          <p class="discret">Aucune action possible : ce stage est interrompu.</p>
        }
      </section>

      @if (s.suiviAccessible) { <app-suivi-listes [suivi]="s" mode="admin" /> }
    } @else if (!erreur()) { <p class="discret">Chargement…</p> }
  `,
})
export class AdminStage {
  private api = inject(ApiService);
  private router = inject(Router);
  id = input.required<string>();

  suivi = signal<SuiviStage | null>(null);
  enseignants = signal<Enseignant[]>([]);
  entreprises = signal<Entreprise[]>([]);
  message = signal('');
  erreur = signal('');

  enseignantId: number | null = null;
  dateSoutenance = '';
  edition = false;
  modif: StageRequest = { sujet: '', description: '', dateDebut: '', dateFin: '', entrepriseId: null };

  constructor() {
    effect(() => this.charger());
    this.api.admin.enseignants().subscribe((l) => this.enseignants.set(l));
    this.api.admin.entreprises().subscribe((l) => this.entreprises.set(l));
  }

  /** Ouvre le formulaire pré-rempli avec les valeurs actuelles du stage. */
  basculerEdition() {
    const s = this.suivi()?.stage;
    if (!this.edition && s) {
      this.modif = {
        sujet: s.sujet, description: s.description ?? '',
        dateDebut: s.dateDebut, dateFin: s.dateFin, entrepriseId: s.entreprise.id ?? null,
      };
    }
    this.edition = !this.edition;
  }

  enregistrerStage() {
    this.message.set('');
    this.erreur.set('');
    this.api.admin.modifierStage(+this.id(), this.modif).subscribe({
      next: () => { this.message.set('Stage modifié.'); this.edition = false; this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  charger() {
    this.api.admin.stage(+this.id()).subscribe({
      next: (s) => this.suivi.set(s),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  private executer(appel: Observable<unknown>, succes: string) {
    this.message.set('');
    this.erreur.set('');
    appel.subscribe({
      next: () => { this.message.set(succes); this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  affecter() {
    this.executer(this.api.admin.affecter(+this.id(), this.enseignantId!), 'Encadrant proposé.');
  }

  action(type: 'annuler' | 'interrompre' | 'annulerSoutenance' | 'confirmerSoutenance') {
    const libelles = {
      annuler: 'Stage annulé.', interrompre: 'Stage interrompu.',
      annulerSoutenance: 'Soutenance annulée.', confirmerSoutenance: 'Soutenance confirmée.',
    };
    if (!confirm('Confirmer cette action ?')) return;
    this.executer(this.api.admin[type](+this.id()), libelles[type]);
  }

  programmer() {
    this.executer(this.api.admin.programmerSoutenance(+this.id(), this.dateSoutenance), 'Soutenance programmée.');
  }

  supprimer() {
    if (!confirm('Supprimer définitivement ce stage ?')) return;
    this.api.admin.supprimerStage(+this.id()).subscribe({
      next: () => this.router.navigate(['/admin']),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
