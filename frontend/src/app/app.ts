import { Component, effect, inject, untracked } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { CartService } from './core/cart.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: `<router-outlet />`,
})
export class App {
  constructor() {
    const auth = inject(AuthService);
    const cart = inject(CartService);
    // Le compteur du panier suit la session : chargé à la connexion, vidé à la déconnexion.
    effect(() => {
      const isCustomer = auth.isCustomer();
      untracked(() => {
        if (isCustomer) {
          cart.load().subscribe({ error: () => cart.clear() });
        } else {
          cart.clear();
        }
      });
    });
  }
}
