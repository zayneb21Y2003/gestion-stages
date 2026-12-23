import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, firstValueFrom, map, of, switchMap, tap, throwError } from 'rxjs';
import { Role, UtilisateurConnecte } from './models';

/** Connexion / déconnexion et utilisateur connecté (stocké dans un signal). */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);

  /** null = personne de connecté ; undefined = pas encore vérifié. */
  readonly utilisateur = signal<UtilisateurConnecte | null | undefined>(undefined);
  readonly role = computed(() => this.utilisateur()?.role ?? null);

  /** Demande au serveur qui est connecté (session existante ?). */
  chargerUtilisateur(): Observable<UtilisateurConnecte | null> {
    return this.http.get<UtilisateurConnecte>('/api/me').pipe(
      catchError(() => of(null)),
      tap((u) => this.utilisateur.set(u)),
    );
  }

  /** Garantit que l'on sait qui est connecté (utilisé par les guards). */
  async verifier(): Promise<UtilisateurConnecte | null> {
    const actuel = this.utilisateur();
    if (actuel !== undefined) return actuel;
    return firstValueFrom(this.chargerUtilisateur());
  }

  /**
   * Point unique d'invalidation locale : appelé quand le serveur
   * répond 401 (session expirée) ou après une déconnexion confirmée.
   */
  invaliderSession(): void {
    this.utilisateur.set(null);
  }

  /**
   * 1. GET /api/csrf : crée le cookie XSRF-TOKEN ;
   * 2. POST /login (formulaire) : Spring Security vérifie email + mot de passe ;
   * 3. GET /api/me : récupérer le rôle.
   */
  connexion(email: string, motDePasse: string): Observable<UtilisateurConnecte | null> {
    const corps = new HttpParams().set('username', email).set('password', motDePasse);
    return this.http.get('/api/csrf').pipe(
      switchMap(() => this.http.post('/login', corps, { responseType: 'text' })),
      switchMap(() => this.chargerUtilisateur()),
    );
  }

  /**
   * Déconnexion confirmée par le serveur uniquement.
   *  - On rafraîchit d'abord le jeton CSRF (GET /api/csrf), puis POST /logout.
   *  - Succès (HTTP 204) : l'utilisateur local est effacé.
   *  - 401 : la session est peut-être déjà expirée ; on le vérifie avec GET /api/me.
   *  - Autre erreur (réseau, 403, 5xx) : l'erreur est renvoyée, l'utilisateur
   *    reste affiché comme connecté et peut réessayer.
   */
  deconnexion(): Observable<void> {
    return this.http.get('/api/csrf').pipe(
      switchMap(() => this.http.post('/logout', null, { observe: 'response', responseType: 'text' })),
      map((reponse) => {
        if (reponse.status !== 204 && reponse.status !== 200) {
          throw new HttpErrorResponse({ status: reponse.status, statusText: 'Réponse inattendue' });
        }
      }),
      tap(() => this.invaliderSession()),
      catchError((e: HttpErrorResponse) => (e.status === 401 ? this.confirmerAbsenceDeSession(e) : throwError(() => e))),
    );
  }

  /** GET /api/me : 401 = vraiment déconnecté ; sinon la déconnexion a échoué. */
  private confirmerAbsenceDeSession(erreurInitiale: HttpErrorResponse): Observable<void> {
    return this.http.get('/api/me', { observe: 'response' }).pipe(
      map(() => 'connecte' as const),
      catchError((e: HttpErrorResponse) => of(e.status === 401 ? ('deconnecte' as const) : ('inconnu' as const))),
      switchMap((etat) => {
        if (etat === 'deconnecte') {
          this.invaliderSession();
          return of(undefined);
        }
        return throwError(() => erreurInitiale);
      }),
    );
  }

  /** Message lisible pour un échec de déconnexion. */
  messageEchecDeconnexion(e: unknown): string {
    const statut = e instanceof HttpErrorResponse ? e.status : -1;
    if (statut === 0) return 'Déconnexion impossible : le serveur ne répond pas. Réessayez.';
    if (statut === 403) return 'Déconnexion refusée (jeton de sécurité). Rechargez la page puis réessayez.';
    if (statut >= 500) return 'Déconnexion impossible : erreur du serveur. Réessayez.';
    return 'La déconnexion n’a pas été confirmée par le serveur. Réessayez.';
  }

  /** Page d'accueil selon le rôle. */
  accueil(role: Role | null | undefined): string {
    switch (role) {
      case 'ADMIN': return '/admin';
      case 'ENSEIGNANT': return '/enseignant';
      case 'ETUDIANT': return '/etudiant';
      default: return '/connexion';
    }
  }
}
