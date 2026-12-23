import { StatutPipe } from './statut.pipe';
import { Component, computed, input, output } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Livrable, Observation, Progression, Reunion, SuiviStage } from '../core/models';

export type Mode = 'admin' | 'enseignant' | 'etudiant';

/**
 * Affiche le suivi d'un stage : réunions, progressions, livrables, observations.
 * Le composant n'appelle pas l'API lui-même : il émet des événements (output)
 * et c'est la page parente qui fait l'appel. Les boutons affichés dépendent du rôle.
 */
@Component({
  selector: 'app-suivi-listes',
  imports: [StatutPipe, DatePipe],
  template: `
    @let s = suivi();
    @let actif = s.stage.statut === 'EN_COURS';
    <!-- Observations : EN_COURS ou TERMINE (ReglesSuiviStage.verifierObservationAutorisee) -->
    @let observationsAutorisees = s.stage.statut === 'EN_COURS' || s.stage.statut === 'TERMINE';

    <!-- ============ Réunions ============ -->
    <section class="carte">
      <h2>Réunions de suivi</h2>
      @if (s.reunions.length === 0) { <p class="liste-vide">Aucune réunion planifiée.</p> }
      @else {
        <table>
          <tr><th>Date</th><th>Objet</th><th>Compte rendu</th>@if (mode() === 'enseignant' && actif) {<th></th>}</tr>
          @for (r of s.reunions; track r.id) {
            <tr>
              <td>{{ r.dateHeure | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ r.objet }}</td>
              <td>{{ r.compteRendu || '—' }}</td>
              @if (mode() === 'enseignant' && actif) {
                <td class="actions">
                  <button class="petit secondaire" (click)="modifierReunion.emit(r)">Modifier</button>
                  <button class="petit danger" (click)="supprimerReunion.emit(r.id)">Supprimer</button>
                </td>
              }
            </tr>
          }
        </table>
      }
    </section>

    <!-- ============ Progressions ============ -->
    <section class="carte">
      <h2>Progressions</h2>
      @if (s.progressions.length === 0) { <p class="liste-vide">Aucune étape déclarée pour l'instant.</p> }
      @for (p of s.progressions; track p.id) {
        <div class="entree">
          <div class="actions" style="justify-content: space-between;">
            <strong>{{ p.titre }}</strong>
            <span class="badge {{ p.statut }}">{{ p.statut | statut }}</span>
          </div>
          <p style="margin: 6px 0;">{{ p.description }}</p>
          <p class="discret" style="margin: 0 0 6px;">
            Déclarée le {{ p.dateDeclaration | date: 'dd/MM/yyyy HH:mm' }}
            @if (p.dateDerniereModification) { · modifiée le {{ p.dateDerniereModification | date: 'dd/MM/yyyy HH:mm' }} }
          </p>

          @if (livrablesDe(p.id).length) {
            <p class="discret" style="margin: 4px 0;">Livrables :
              @for (l of livrablesDe(p.id); track l.id) {
                <span>{{ l.titre }}@if (!$last) {, }</span>
              }
            </p>
          }
          @for (o of observationsDeProgression(p.id); track o.id) {
            <p class="annotation">{{ o.contenu }}
              <small>{{ o.progressionId === p.id ? 'Sur cette étape' : 'Liée, sur le livrable' + cibleDetail(o) }}
                — {{ o.auteur.prenom }} {{ o.auteur.nom }}, le {{ o.dateCreation | date: 'dd/MM/yyyy à HH:mm' }}</small>
            </p>
          }

          <div class="actions">
            @if (mode() === 'enseignant' && actif && p.statut === 'EN_ATTENTE') {
              <button class="petit succes" (click)="validerProgression.emit(p.id)">Valider</button>
              <button class="petit danger" (click)="corrigerProgression.emit(p.id)">Demander une correction</button>
            }
            @if (mode() === 'enseignant' && observationsAutorisees) {
              <button class="petit secondaire" (click)="observer.emit({ progressionId: p.id })">Observation</button>
            }
            @if (mode() === 'etudiant' && actif && p.statut !== 'VALIDEE') {
              <button class="petit secondaire" (click)="modifierProgression.emit(p)">Modifier</button>
            }
          </div>
        </div>
      }
    </section>

    <!-- ============ Livrables ============ -->
    <section class="carte">
      <h2>Livrables</h2>
      @if (s.livrables.length === 0) { <p class="liste-vide">Aucun livrable déposé.</p> }
      @else {
        <table>
          <tr><th>Titre</th><th>Lien</th><th>Déposé le</th><th>Progression</th><th></th></tr>
          @for (l of s.livrables; track l.id) {
            <tr>
              <td>{{ l.titre }}<br /><span class="discret">{{ l.description }}</span>
                @for (o of observationsDeLivrable(l.id); track o.id) {
                  <p class="annotation">{{ o.contenu }}
                    <small>{{ o.livrableId === l.id ? 'Sur ce livrable' : 'Liée, sur l’étape' + cibleDetail(o) }}
                      — {{ o.auteur.prenom }} {{ o.auteur.nom }}, le {{ o.dateCreation | date: 'dd/MM/yyyy' }}</small>
                  </p>
                }
              </td>
              <td>@if (l.lien) { <a [href]="l.lien" target="_blank" rel="noopener">ouvrir</a> } @else { — }</td>
              <td>{{ l.dateDepot | date: 'dd/MM/yyyy' }}</td>
              <td>
                <div>{{ l.progressionId ? titreProgression(l.progressionId) : 'Livrable général' }}</div>
                @if (mode() === 'etudiant' && actif && peutReassocier(l)) {
                  <div class="actions" style="margin-top: 6px;">
                    <select #choix [attr.aria-label]="'Nouvelle étape pour ' + l.titre">
                      @for (p of ciblesReassociation(l); track p.id) { <option [value]="p.id">{{ p.titre }}</option> }
                    </select>
                    <button class="petit secondaire" (click)="associer.emit({ livrableId: l.id, progressionId: +choix.value })">
                      {{ l.progressionId ? 'Déplacer' : 'Associer' }}
                    </button>
                  </div>
                }
              </td>
              <td>
                @if (mode() === 'enseignant' && observationsAutorisees) {
                  <button class="petit secondaire" (click)="observer.emit({ livrableId: l.id })">Observation</button>
                }
              </td>
            </tr>
          }
        </table>
      }
    </section>

    <!-- ============ Observations générales ============ -->
    <section class="carte marge">
      <h2>Remarques de l'encadrant</h2>
      @if (s.observations.length === 0) { <p class="liste-vide">Pas encore de remarque.</p> }
      @for (o of s.observations; track o.id) {
        <p class="annotation">{{ o.contenu }}
          <small>{{ libelleCible[o.cible] }}{{ cibleDetail(o) }} — {{ o.auteur.prenom }} {{ o.auteur.nom }}, le {{ o.dateCreation | date: 'dd/MM/yyyy à HH:mm' }}</small>
        </p>
      }
    </section>
  `,
})
export class SuiviListes {
  suivi = input.required<SuiviStage>();
  mode = input.required<Mode>();

  // Événements envoyés à la page parente
  modifierReunion = output<Reunion>();
  supprimerReunion = output<number>();
  validerProgression = output<number>();
  corrigerProgression = output<number>();
  modifierProgression = output<Progression>();
  observer = output<{ progressionId?: number; livrableId?: number }>();
  associer = output<{ livrableId: number; progressionId: number }>();

  /** Progressions auxquelles on peut encore rattacher un livrable (non validées). */
  progressionsOuvertes = computed(() => this.suivi().progressions.filter((p) => p.statut !== 'VALIDEE'));

  livrablesDe(pid: number): Livrable[] {
    return this.suivi().livrables.filter((l) => l.progressionId === pid);
  }

  /**
   * Même résultat que ObservationServiceImpl.findToutesByProgression() :
   * observations directes de l'étape + observations de ses livrables associés.
   */
  observationsDeProgression(pid: number): Observation[] {
    const livrables = new Set(this.livrablesDe(pid).map((l) => l.id));
    return this.trierSansDoublon(this.suivi().observations.filter(
      (o) => o.progressionId === pid || (o.livrableId !== null && livrables.has(o.livrableId))));
  }

  /**
   * Même résultat que ObservationServiceImpl.findToutesByLivrable() :
   * observations directes du livrable + observations directes de son étape.
   * (Pas celles des autres livrables de la même étape.)
   */
  observationsDeLivrable(lid: number): Observation[] {
    const pid = this.suivi().livrables.find((l) => l.id === lid)?.progressionId ?? null;
    return this.trierSansDoublon(this.suivi().observations.filter(
      (o) => o.livrableId === lid || (pid !== null && o.progressionId === pid)));
  }

  /** Tri du plus récent au plus ancien, sans doublon d'identifiant. */
  private trierSansDoublon(liste: Observation[]): Observation[] {
    const vues = new Map<number, Observation>();
    liste.forEach((o) => vues.set(o.id, o));
    return [...vues.values()].sort((a, b) => b.dateCreation.localeCompare(a.dateCreation));
  }

  /**
   * Réassociation (LivrableServiceImpl.associerProgression) :
   * impossible de quitter une étape validée ; la cible doit être non validée
   * et différente de l'étape actuelle.
   */
  peutReassocier(l: Livrable): boolean {
    if (l.progressionId !== null) {
      const actuelle = this.suivi().progressions.find((p) => p.id === l.progressionId);
      if (actuelle?.statut === 'VALIDEE') return false;
    }
    return this.ciblesReassociation(l).length > 0;
  }

  ciblesReassociation(l: Livrable): Progression[] {
    return this.progressionsOuvertes().filter((p) => p.id !== l.progressionId);
  }
  libelleCible = { STAGE: 'Remarque générale', PROGRESSION: 'Sur l\'étape', LIVRABLE: 'Sur le livrable' };

  cibleDetail(o: Observation): string {
    if (o.progressionId) return ` « ${this.titreProgression(o.progressionId)} »`;
    if (o.livrableId) return ` « ${this.suivi().livrables.find((l) => l.id === o.livrableId)?.titre ?? ''} »`;
    return '';
  }

  titreProgression(pid: number): string {
    return this.suivi().progressions.find((p) => p.id === pid)?.titre ?? `#${pid}`;
  }
}
