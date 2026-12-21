import { HttpErrorResponse } from '@angular/common/http';

/** Transforme une erreur HTTP en message lisible (utilise ErreurDTO du backend). */
export function messageErreur(e: unknown): string {
  if (e instanceof HttpErrorResponse) {
    const corps = e.error;
    if (corps && typeof corps === 'object' && corps.message) {
      const champs = corps.champs ? Object.values(corps.champs).join(' ') : '';
      return champs ? `${corps.message} ${champs}` : corps.message;
    }
    if (e.status === 0) return 'Serveur injoignable : Spring Boot est-il démarré ?';
    if (e.status === 401) return 'Session expirée, reconnectez-vous.';
    if (e.status === 403) return 'Accès refusé.';
    return `Erreur ${e.status}`;
  }
  return 'Erreur inattendue.';
}
