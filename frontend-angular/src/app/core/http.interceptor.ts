import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

/**
 * Ajouté à chaque requête HTTP :
 *  - withCredentials : envoyer le cookie de session JSESSIONID ;
 *  - X-Requested-With : dire à Spring Security "je suis Angular"
 *    (réponses 200/401 au lieu de redirections HTML).
 * En cas de 401 (session expirée), retour à la page de connexion.
 * Le jeton CSRF (cookie XSRF-TOKEN -> en-tête X-XSRF-TOKEN) est géré
 * automatiquement par HttpClient.
 */
export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const requete = req.clone({
    withCredentials: true,
    setHeaders: { 'X-Requested-With': 'XMLHttpRequest' },
  });
  return next(requete).pipe(
    catchError((err) => {
      const estLogin = req.url.endsWith('/login') || req.url.endsWith('/api/me');
      if (err.status === 401 && !estLogin) {
        router.navigate(['/connexion']);
      }
      return throwError(() => err);
    }),
  );
};
