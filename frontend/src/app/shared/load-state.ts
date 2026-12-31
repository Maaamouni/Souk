import { Component, input } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Loader } from '../core/loader';

/** Affiché tant qu'une donnée n'est pas là : attente, ou erreur avec un bouton pour réessayer. */
@Component({
  selector: 'app-load-state',
  imports: [MatButtonModule, MatProgressSpinnerModule],
  template: `
    @if (loader().error(); as message) {
      <div class="notice" role="alert">
        <p>{{ message }}</p>
        <button matButton="outlined" type="button" (click)="loader().load()">Réessayer</button>
      </div>
    } @else {
      <div class="notice" role="status">
        <mat-spinner diameter="32" aria-label="Chargement" />
      </div>
    }
  `,
})
export class LoadState {
  readonly loader = input.required<Loader<unknown>>();
}
