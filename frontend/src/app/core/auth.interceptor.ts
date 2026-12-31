import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/** Ajoute le jeton aux appels de l'API et renvoie vers la connexion si la session n'est plus valable. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const isLoginOrRegister = /^\/api\/auth\/(login|register)$/.test(request.url);

  if (!request.url.startsWith('/api/') || isLoginOrRegister) {
    return next(request);
  }

  const token = auth.validToken();
  const authorized = token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;

  return next(authorized).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        auth.logout();
        router.navigate(['/connexion'], { queryParams: { retour: router.url, expiree: true } });
      }
      return throwError(() => error);
    }),
  );
};
