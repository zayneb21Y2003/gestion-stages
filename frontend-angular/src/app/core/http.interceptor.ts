import { HttpInterceptorFn } from '@angular/common/http';
import { Injector, inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/** Requêtes dont le 401 est traité par l'appelant (pas de redirection). */
const URLS_SANS_REDIRECTION = ['/login', '/logout', '/api/me', '/api/csrf'];

/**
 * Ajouté à chaque requête HTTP :
 *  - withCredentials : envoyer le cookie de session JSESSIONID ;
 *  - X-Requested-With : dire à Spring Security "je suis Angular"
 *    (réponses 200/401 au lieu de redirections HTML).
 * Sur un 401 d'une requête protégée (session expirée) :
 *  1. l'utilisateur local est effacé (AuthService.invaliderSession) ;
 *  2. puis redirection vers /connexion (une seule fois, sans boucle).
 * Le jeton CSRF (cookie XSRF-TOKEN -> en-tête X-XSRF-TOKEN) est géré
 * automatiquement par HttpClient.
 */
export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  // AuthService est récupéré au moment de l'erreur (Injector) :
  // AuthService dépend de HttpClient, on évite ainsi toute dépendance circulaire.
  const injector = inject(Injector);

  const requete = req.clone({
    withCredentials: true,
    setHeaders: { 'X-Requested-With': 'XMLHttpRequest' },
  });

  return next(requete).pipe(
    catchError((err) => {
      const chemin = req.url.split('?')[0];
      const traiteParLAppelant = URLS_SANS_REDIRECTION.some((u) => chemin.endsWith(u));
      if (err.status === 401 && !traiteParLAppelant) {
        injector.get(AuthService).invaliderSession();
        if (!router.url.startsWith('/connexion')) {
          router.navigate(['/connexion']);
        }
      }
      return throwError(() => err);
    }),
  );
};
