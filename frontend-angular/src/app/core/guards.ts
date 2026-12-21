import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './models';

/**
 * Guard = garde de navigation : décide si une route peut s'ouvrir.
 * Exemple : un étudiant qui tape /admin est renvoyé vers son espace.
 * (La vraie sécurité reste côté serveur : le guard ne fait que du confort.)
 */
export function roleGuard(role: Role): CanActivateFn {
  return async () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const u = await auth.verifier();
    if (!u) return router.createUrlTree(['/connexion']);
    if (u.role !== role) return router.createUrlTree([auth.accueil(u.role)]);
    return true;
  };
}

/** Page de connexion : si déjà connecté, aller directement à son espace. */
export const inviteGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const u = await auth.verifier();
  return u ? router.createUrlTree([auth.accueil(u.role)]) : true;
};
