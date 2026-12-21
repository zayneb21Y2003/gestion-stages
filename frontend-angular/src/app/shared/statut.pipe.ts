import { Pipe, PipeTransform } from '@angular/core';

/** Affiche un statut technique (EN_COURS) en français lisible (En cours). */
@Pipe({ name: 'statut' })
export class StatutPipe implements PipeTransform {
  private static readonly LIBELLES: Record<string, string> = {
    PLANIFIE: 'En attente', EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé', INTERROMPU: 'Interrompu',
    EN_ATTENTE: 'À évaluer', VALIDEE: 'Validée', A_CORRIGER: 'À corriger',
    NON_PLANIFIEE: 'Non planifiée', PLANIFIEE: 'Planifiée', REALISEE: 'Réalisée', ANNULEE: 'Annulée',
  };
  transform(valeur: string | null | undefined): string {
    return valeur ? (StatutPipe.LIBELLES[valeur] ?? valeur) : '';
  }
}
