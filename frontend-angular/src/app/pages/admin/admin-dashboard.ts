import { StatutPipe } from '../../shared/statut.pipe';
import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { messageErreur } from '../../core/erreur';
import { Entreprise, Etudiant, Stage, StageRequest } from '../../core/models';

/** Administrateur : statistiques, liste des stages, création d'un stage. */
@Component({
  selector: 'app-admin-dashboard',
  imports: [StatutPipe, RouterLink, DatePipe, FormsModule],
  template: `
    <header class="entete-page"><div><h1>Stages de la promotion</h1><p>Créez un stage, proposez un encadrant et suivez l'avancement.</p></div></header>
    @if (message()) { <div class="alerte ok">{{ message() }}</div> }
    @if (erreur()) { <div class="alerte erreur">{{ erreur() }}</div> }

    <div class="registre" aria-label="Statistiques">
      @for (cle of clesStats; track cle) {
        <div><b>{{ stats()[cle] || 0 }}</b><span>{{ libelles[cle] }}</span></div>
      }
    </div>

    <section class="carte">
      <div class="actions" style="justify-content: space-between;">
        <h2 style="margin: 0;">Stages</h2>
        <button (click)="formulaireOuvert = !formulaireOuvert">{{ formulaireOuvert ? 'Fermer' : '+ Nouveau stage' }}</button>
      </div>

      @if (formulaireOuvert) {
        <form class="formulaire" (ngSubmit)="creer()" style="margin: 16px 0; padding-bottom: 16px; border-bottom: 1px solid var(--bord);">
          <label>Sujet <input name="sujet" [(ngModel)]="nouveau.sujet" required /></label>
          <label>Étudiant
            <select name="etudiantId" [(ngModel)]="nouveau.etudiantId" required>
              <option [ngValue]="null">— choisir —</option>
              @for (e of etudiants(); track e.id) { <option [ngValue]="e.id">{{ e.prenom }} {{ e.nom }} ({{ e.matricule }})</option> }
            </select>
          </label>
          <label>Entreprise
            <select name="entrepriseId" [(ngModel)]="nouveau.entrepriseId" required>
              <option [ngValue]="null">— choisir —</option>
              @for (e of entreprises(); track e.id) { <option [ngValue]="e.id">{{ e.nom }}</option> }
            </select>
          </label>
          <label>Début <input type="date" name="dateDebut" [(ngModel)]="nouveau.dateDebut" required /></label>
          <label>Fin <input type="date" name="dateFin" [(ngModel)]="nouveau.dateFin" required /></label>
          <label class="pleine">Description <textarea name="description" [(ngModel)]="nouveau.description"></textarea></label>
          <div><button type="submit">Créer</button></div>
        </form>
      }

      <table style="margin-top: 12px;">
        <tr><th>Sujet</th><th>Étudiant</th><th>Entreprise</th><th>Encadrant</th><th>Période</th><th>Statut</th></tr>
        @for (s of stages(); track s.id) {
          <tr>
            <td><a [routerLink]="['/admin/stages', s.id]">{{ s.sujet }}</a></td>
            <td>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}</td>
            <td>{{ s.entreprise.nom }}</td>
            <td>
              @if (s.encadrant) { {{ s.encadrant.prenom }} {{ s.encadrant.nom }}
                @if (!s.encadrementAccepte) { <span class="discret">(proposé)</span> } }
              @else { <span class="discret">—</span> }
            </td>
            <td>{{ s.dateDebut | date: 'dd/MM/yy' }} → {{ s.dateFin | date: 'dd/MM/yy' }}</td>
            <td><span class="badge {{ s.statut }}">{{ s.statut | statut }}</span></td>
          </tr>
        } @empty { <tr><td colspan="6" class="liste-vide">Aucun stage.</td></tr> }
      </table>
    </section>
  `,
})
export class AdminDashboard {
  private api = inject(ApiService);

  stats = signal<Record<string, number>>({});
  stages = signal<Stage[]>([]);
  etudiants = signal<Etudiant[]>([]);
  entreprises = signal<Entreprise[]>([]);
  message = signal('');
  erreur = signal('');

  formulaireOuvert = false;
  nouveau: StageRequest = this.vide();

  clesStats = ['TOTAL_STAGES', 'EN_COURS', 'PLANIFIE', 'TERMINE', 'INTERROMPU', 'ANNULE',
    'TOTAL_ETUDIANTS', 'TOTAL_ENSEIGNANTS', 'TOTAL_ENTREPRISES'];
  libelles: Record<string, string> = {
    TOTAL_STAGES: 'stages', EN_COURS: 'en cours', PLANIFIE: 'en attente', TERMINE: 'terminés',
    INTERROMPU: 'interrompus', ANNULE: 'annulés', TOTAL_ETUDIANTS: 'étudiants',
    TOTAL_ENSEIGNANTS: 'enseignants', TOTAL_ENTREPRISES: 'entreprises',
  };

  constructor() { this.charger(); }

  private vide(): StageRequest {
    return { sujet: '', description: '', dateDebut: '', dateFin: '', etudiantId: null, entrepriseId: null };
  }

  charger() {
    // forkJoin : lancer plusieurs appels en parallèle et attendre qu'ils finissent tous
    forkJoin({
      stats: this.api.admin.statistiques(),
      stages: this.api.admin.stages(),
      etudiants: this.api.admin.etudiants(),
      entreprises: this.api.admin.entreprises(),
    }).subscribe({
      next: (r) => {
        this.stats.set(r.stats);
        this.stages.set(r.stages);
        this.etudiants.set(r.etudiants);
        this.entreprises.set(r.entreprises);
      },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  creer() {
    this.message.set('');
    this.erreur.set('');
    this.api.admin.creerStage(this.nouveau).subscribe({
      next: (s) => {
        this.message.set(`Stage « ${s.sujet} » créé.`);
        this.nouveau = this.vide();
        this.formulaireOuvert = false;
        this.charger();
      },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
