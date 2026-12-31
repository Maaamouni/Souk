import { HttpErrorResponse } from '@angular/common/http';
import { FormGroup } from '@angular/forms';
import { ApiError } from './models';

/** Message lisible pour l'utilisateur, quelle que soit l'erreur reçue. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const message = (error.error as ApiError | null)?.message;
    if (typeof message === 'string') {
      return message;
    }
    if (error.status === 0 || error.status >= 502) {
      return 'Le serveur ne répond pas. Vérifiez votre connexion puis réessayez.';
    }
  }
  return 'Une erreur est survenue. Réessayez dans un instant.';
}

/** Place les erreurs de validation renvoyées par le serveur sous les champs concernés. */
export function showFieldErrors(form: FormGroup, error: unknown): void {
  const fieldErrors = error instanceof HttpErrorResponse ? (error.error as ApiError | null)?.fieldErrors : null;
  for (const [field, message] of Object.entries(fieldErrors ?? {})) {
    const control = form.get(field);
    control?.setErrors({ server: message });
    control?.markAsTouched();
  }
}
