import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { errorMessage } from './api-error';

/** Messages brefs en bas de l'écran. */
@Injectable({ providedIn: 'root' })
export class NotifyService {
  private readonly snackBar = inject(MatSnackBar);

  success(message: string): void {
    this.snackBar.open(message, 'Fermer', { duration: 4000 });
  }

  error(error: unknown): void {
    this.snackBar.open(errorMessage(error), 'Fermer', { duration: 7000, politeness: 'assertive' });
  }
}
