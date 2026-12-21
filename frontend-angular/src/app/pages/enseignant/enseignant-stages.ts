import { StatutPipe } from '../../shared/statut.pipe';
import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { messageErreur } from '../../core/erreur';
import { Stage } from '../../core/models';

/** Enseignant : propositions d'encadrement à traiter + stagiaires suivis. */
@Component({
  selector: 'app-enseignant-stages',
  imports: [StatutPipe, RouterLink, DatePipe],
  template: `
    <header class="entete-page"><div><h1>Mes stagiaires</h1><p>Répondez aux propositions d'encadrement puis suivez chaque stage.</p></div></header>
    @if (message()) { <div class="alerte ok">{{ message() }}</div> }
    @if (erreur()) { <div class="alerte erreur">{{ erreur() }}</div> }

    @if (propositions().length) {
      <section class="carte marge">
        <h2>Propositions d'encadrement en attente</h2>
        <table>
          <tr><th>Sujet</th><th>Étudiant</th><th>Entreprise</th><th></th></tr>
          @for (s of propositions(); track s.id) {
            <tr>
              <td>{{ s.sujet }}</td>
              <td>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}</td>
              <td>{{ s.entreprise.nom }}</td>
              <td class="actions">
                <button class="petit succes" (click)="accepter(s)">Accepter</button>
                <button class="petit danger" (click)="refuser(s)">Refuser</button>
              </td>
            </tr>
          }
        </table>
      </section>
    }

    <section class="carte">
      <h2>Stages encadrés</h2>
      @if (encadres().length === 0) { <p class="liste-vide">Vous n'encadrez aucun stage pour le moment.</p> }
      @else {
        <table>
          <tr><th>Sujet</th><th>Étudiant</th><th>Entreprise</th><th>Période</th><th>Statut</th></tr>
          @for (s of encadres(); track s.id) {
            <tr>
              <td><a [routerLink]="['/enseignant/stages', s.id]">{{ s.sujet }}</a></td>
              <td>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}</td>
              <td>{{ s.entreprise.nom }}</td>
              <td>{{ s.dateDebut | date: 'dd/MM/yy' }} → {{ s.dateFin | date: 'dd/MM/yy' }}</td>
              <td><span class="badge {{ s.statut }}">{{ s.statut | statut }}</span></td>
            </tr>
          }
        </table>
      }
    </section>
  `,
})
export class EnseignantStages {
  private api = inject(ApiService);
  stages = signal<Stage[]>([]);
  message = signal('');
  erreur = signal('');

  // computed : recalculé automatiquement quand "stages" change
  propositions = computed(() => this.stages().filter((s) => s.statut === 'PLANIFIE'));
  encadres = computed(() => this.stages().filter((s) => s.statut !== 'PLANIFIE'));

  constructor() { this.charger(); }

  charger() {
    this.api.enseignant.stages().subscribe({
      next: (s) => this.stages.set(s),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  accepter(s: Stage) {
    this.api.enseignant.accepter(s.id).subscribe({
      next: () => { this.message.set(`Encadrement de « ${s.sujet} » accepté.`); this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  refuser(s: Stage) {
    if (!confirm(`Refuser l'encadrement de « ${s.sujet} » ?`)) return;
    this.api.enseignant.refuser(s.id).subscribe({
      next: () => { this.message.set('Proposition refusée.'); this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
