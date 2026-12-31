import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './models';

/**
 * Les guards évitent d'afficher une page inutilisable.
 * La vraie protection est côté serveur, dans SecurityConfig.java.
 */
function requireRole(role: Role): CanActivateFn {
  return (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.validToken()) {
      return router.createUrlTree(['/connexion'], { queryParams: { retour: state.url } });
    }
    return auth.user()?.role === role || router.createUrlTree([homeFor(auth)]);
  };
}

export const customerGuard = requireRole('CUSTOMER');
export const adminGuard = requireRole('ADMIN');

/** Connexion et inscription : inutiles si l'on est déjà connecté. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return !auth.validToken() || inject(Router).createUrlTree([homeFor(auth)]);
};

/** Page d'arrivée après connexion, selon le rôle. */
export function homeFor(auth: AuthService): string {
  return auth.isAdmin() ? '/admin' : '/compte';
}
