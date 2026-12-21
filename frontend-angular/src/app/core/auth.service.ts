import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, firstValueFrom, map, of, switchMap, tap } from 'rxjs';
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

  deconnexion(): Observable<void> {
    return this.http.post('/logout', null, { responseType: 'text' }).pipe(
      catchError(() => of('')),
      tap(() => this.utilisateur.set(null)),
      map(() => undefined),
    );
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
