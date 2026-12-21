import { StatutPipe } from './statut.pipe';
import { Component, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Stage } from '../core/models';

/** En-tête d'un stage (réutilisé par les trois rôles). */
@Component({
  selector: 'app-stage-entete',
  imports: [StatutPipe, DatePipe],
  template: `
    @let s = stage();
    <div class="carte">
      <div class="actions" style="justify-content: space-between;">
        <h1 style="margin: 0;">{{ s.sujet }}</h1>
        <span class="badge {{ s.statut }}">{{ s.statut | statut }}</span>
      </div>
      @if (s.description) { <p>{{ s.description }}</p> }
      <table>
        <tr><th>Étudiant</th><td>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}</td>
            <th>Entreprise</th><td>{{ s.entreprise.nom }}</td></tr>
        <tr><th>Période</th><td>du {{ s.dateDebut | date: 'dd/MM/yyyy' }} au {{ s.dateFin | date: 'dd/MM/yyyy' }}</td>
            <th>Encadrant</th>
            <td>
              @if (s.encadrant) {
                {{ s.encadrant.prenom }} {{ s.encadrant.nom }}
                @if (!s.encadrementAccepte) { <span class="discret">(en attente de réponse)</span> }
              } @else { <span class="discret">—</span> }
            </td></tr>
        <tr><th>Soutenance</th>
            <td colspan="3">
              <span class="badge {{ s.statutSoutenance }}">{{ s.statutSoutenance | statut }}</span>
              @if (s.dateSoutenance) { le {{ s.dateSoutenance | date: 'dd/MM/yyyy à HH:mm' }} }
            </td></tr>
      </table>
    </div>
  `,
})
export class StageEntete {
  stage = input.required<Stage>();
}
