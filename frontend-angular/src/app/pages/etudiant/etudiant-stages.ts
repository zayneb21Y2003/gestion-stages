import { StatutPipe } from '../../shared/statut.pipe';
import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { messageErreur } from '../../core/erreur';
import { Stage } from '../../core/models';

/** Étudiant : liste de ses stages. */
@Component({
  selector: 'app-etudiant-stages',
  imports: [StatutPipe, RouterLink, DatePipe],
  template: `
    <header class="entete-page"><div><h1>Mon stage</h1><p>Ouvrez un stage pour suivre vos étapes, livrables et les remarques de votre encadrant.</p></div></header>
    @if (erreur()) { <div class="alerte erreur">{{ erreur() }}</div> }
    <div class="carte">
      @if (stages() === null) { <p class="discret">Chargement…</p> }
      @else if (stages()!.length === 0) { <p class="liste-vide">Aucun stage ne vous est encore attribué.</p> }
      @else {
        <table>
          <tr><th>Sujet</th><th>Entreprise</th><th>Période</th><th>Encadrant</th><th>Statut</th></tr>
          @for (s of stages(); track s.id) {
            <tr>
              <td><a [routerLink]="['/etudiant/stages', s.id]">{{ s.sujet }}</a></td>
              <td>{{ s.entreprise.nom }}</td>
              <td>{{ s.dateDebut | date: 'dd/MM/yy' }} → {{ s.dateFin | date: 'dd/MM/yy' }}</td>
              <td>{{ s.encadrant ? s.encadrant.prenom + ' ' + s.encadrant.nom : '—' }}</td>
              <td><span class="badge {{ s.statut }}">{{ s.statut | statut }}</span></td>
            </tr>
          }
        </table>
      }
    </div>
  `,
})
export class EtudiantStages {
  private api = inject(ApiService);
  stages = signal<Stage[] | null>(null);
  erreur = signal('');

  constructor() {
    this.api.etudiant.stages().subscribe({
      next: (s) => this.stages.set(s),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
