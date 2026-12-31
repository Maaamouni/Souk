import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink, MatButtonModule],
  template: `
    <div class="notice">
      <h1>Page introuvable</h1>
      <p>Cette adresse ne correspond à aucune page.</p>
      <a matButton="filled" routerLink="/">Retour à l’accueil</a>
    </div>
  `,
})
export class NotFound {}
