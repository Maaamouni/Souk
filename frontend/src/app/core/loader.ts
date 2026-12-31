import { signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';
import { errorMessage } from './api-error';

/**
 * État d'une donnée chargée depuis l'API : en cours, reçue ou en erreur.
 * À afficher avec <app-load-state> tant que data() est null.
 */
export class Loader<T> {
  readonly data = signal<T | null>(null);
  readonly error = signal<string | null>(null);

  private subscription?: Subscription;

  constructor(private readonly request: () => Observable<T>) {}

  load(): void {
    this.subscription?.unsubscribe();
    this.error.set(null);
    this.subscription = this.request().subscribe({
      next: (value) => this.data.set(value),
      error: (error) => {
        this.data.set(null);
        this.error.set(errorMessage(error));
      },
    });
  }
}
