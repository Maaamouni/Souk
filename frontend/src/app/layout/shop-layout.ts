import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { CartService } from '../core/cart.service';
import { SHOP } from '../core/shop.config';

/** En-tête et pied de page de la boutique. */
@Component({
  selector: 'app-shop-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <a class="skip-link" href="#contenu" (click)="skip($event, main)">Aller au contenu</a>
    <header class="site-header">
      <div class="wrap">
        <a class="logo" routerLink="/"><img src="favicon.svg" alt="" />{{ shop.name }}</a>
        <nav aria-label="Navigation principale">
          <a routerLink="/produits" routerLinkActive="is-active">Produits</a>
          @if (auth.isAdmin()) {
            <a routerLink="/admin">Administration</a>
          } @else {
            @if (auth.isCustomer()) {
              <a routerLink="/compte" routerLinkActive="is-active">Mon compte</a>
            }
            <a routerLink="/panier" routerLinkActive="is-active" class="cart-link">
              Panier
              @if (cart.count(); as count) {
                <span class="count" [attr.aria-label]="count + ' article(s)'">{{ count }}</span>
              }
            </a>
          }
          @if (auth.user()) {
            <button type="button" (click)="logout()">Déconnexion</button>
          } @else {
            <a routerLink="/connexion" routerLinkActive="is-active">Connexion</a>
            <a routerLink="/inscription" class="nav-cta">Créer un compte</a>
          }
        </nav>
      </div>
    </header>

    <main #main id="contenu" class="wrap" tabindex="-1"><router-outlet /></main>

    <footer class="site-footer">
      <div class="wrap">
        <div>
          <strong>{{ shop.name }}</strong>
          <p>Paiement à la livraison, partout au {{ shop.country }}.</p>
        </div>
        <nav aria-label="Liens utiles">
          <a routerLink="/produits">Produits</a>
          <a routerLink="/compte/commandes">Suivre ma commande</a>
          <a routerLink="/compte/support">Aide</a>
          <a [href]="'mailto:' + shop.email">{{ shop.email }}</a>
        </nav>
      </div>
    </footer>
  `,
})
export class ShopLayout {
  protected readonly auth = inject(AuthService);
  protected readonly cart = inject(CartService);
  protected readonly shop = SHOP;
  private readonly router = inject(Router);

  protected skip(event: Event, main: HTMLElement): void {
    event.preventDefault();
    main.focus();
  }

  protected logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/');
  }
}
