import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { CartService } from '../../core/cart.service';
import { Loader } from '../../core/loader';
import { Cart, CartItem } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { LoadState } from '../../shared/load-state';
import { ProductImage } from '../../shared/product-image';
import { QuantityStepper } from '../../shared/quantity-stepper';

@Component({
  selector: 'app-cart',
  imports: [CurrencyPipe, RouterLink, MatButtonModule, LoadState, ProductImage, QuantityStepper],
  template: `
    <h1>Panier</h1>
    @if (cartService.cart(); as cart) {
      @if (cart.items.length === 0) {
        <div class="notice">
          <p>Votre panier est vide.</p>
          <a matButton="filled" routerLink="/produits">Voir les produits</a>
        </div>
      } @else {
        <div class="with-summary">
          <ul class="cart-lines">
            @for (item of cart.items; track item.id) {
              <li>
                <app-product-image [src]="item.imageUrl" [name]="item.productName" />
                <div class="cart-line-text">
                  <a [routerLink]="['/produits', item.productId]">{{ item.productName }}</a>
                  <span class="muted">{{ item.unitPrice | currency }} l’unité</span>
                  @if (!item.available) {
                    <span class="stock is-out">{{ problem(item) }}</span>
                  }
                </div>
                <app-quantity-stepper
                  [value]="item.quantity"
                  [max]="item.availableStock"
                  [disabled]="busy()"
                  (valueChange)="run(cartService.update(item.id, $event))"
                />
                <strong class="cart-line-total">{{ item.subtotal | currency }}</strong>
                <button matButton type="button" [disabled]="busy()" (click)="run(cartService.remove(item.id))">
                  Retirer
                </button>
              </li>
            }
          </ul>
          <aside class="panel summary">
            <h2>Récapitulatif</h2>
            <dl>
              <div>
                <dt>Livraison</dt>
                <dd>Offerte</dd>
              </div>
              <div class="total">
                <dt>Total</dt>
                <dd>{{ cart.totalAmount | currency }}</dd>
              </div>
            </dl>
            @if (canCheckout()) {
              <a matButton="filled" routerLink="/commande">Passer la commande</a>
            } @else {
              <p class="form-error">Corrigez les articles signalés pour continuer.</p>
            }
          </aside>
        </div>
      }
    } @else {
      <app-load-state [loader]="loader" />
    }
  `,
})
export class CartPage {
  protected readonly cartService = inject(CartService);
  private readonly notify = inject(NotifyService);
  protected readonly loader = new Loader(() => this.cartService.load());
  protected readonly busy = signal(false);
  protected readonly canCheckout = computed(() => this.cartService.cart()?.items.every((item) => item.available));

  constructor() {
    this.loader.load();
  }

  protected problem(item: CartItem): string {
    const stockIsShort = item.availableStock > 0 && item.quantity > item.availableStock;
    return stockIsShort ? `Il n’en reste que ${item.availableStock}.` : 'Ce produit n’est plus disponible. Retirez-le.';
  }

  protected run(request: Observable<Cart>): void {
    this.busy.set(true);
    request.subscribe({
      next: () => this.busy.set(false),
      error: (error) => {
        this.busy.set(false);
        this.notify.error(error);
        this.loader.load();
      },
    });
  }
}
