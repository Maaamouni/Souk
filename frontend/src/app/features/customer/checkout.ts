import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { Router, RouterLink } from '@angular/router';
import { errorMessage, showFieldErrors } from '../../core/api-error';
import { CartService } from '../../core/cart.service';
import { Loader } from '../../core/loader';
import { OrderService } from '../../core/order.service';
import { SHOP } from '../../core/shop.config';
import { Field } from '../../shared/field';
import { LoadState } from '../../shared/load-state';

@Component({
  selector: 'app-checkout',
  imports: [CurrencyPipe, ReactiveFormsModule, RouterLink, MatButtonModule, Field, LoadState],
  template: `
    <a class="back" routerLink="/panier">← Panier</a>
    <h1>Commander</h1>
    @if (cart.data(); as content) {
      @if (content.items.length === 0) {
        <div class="notice">
          <p>Votre panier est vide.</p>
          <a matButton="filled" routerLink="/produits">Voir les produits</a>
        </div>
      } @else {
        <form class="with-summary" [formGroup]="form" (ngSubmit)="submit()">
          <section class="panel">
            <h2>Adresse de livraison</h2>
            <app-field label="Adresse" autocomplete="street-address" [control]="form.controls.shippingAddress" />
            <div class="field-row">
              <app-field label="Code postal" autocomplete="postal-code" [control]="form.controls.shippingPostalCode" />
              <app-field label="Ville" autocomplete="address-level2" [control]="form.controls.shippingCity" />
            </div>
            <app-field label="Pays" autocomplete="country-name" [control]="form.controls.shippingCountry" />
          </section>
          <aside class="panel summary">
            <h2>Votre commande</h2>
            <dl>
              @for (item of content.items; track item.id) {
                <div>
                  <dt>{{ item.quantity }} × {{ item.productName }}</dt>
                  <dd>{{ item.subtotal | currency }}</dd>
                </div>
              }
              <div>
                <dt>Livraison</dt>
                <dd>Offerte</dd>
              </div>
              <div class="total">
                <dt>À payer à la livraison</dt>
                <dd>{{ content.totalAmount | currency }}</dd>
              </div>
            </dl>
            @if (error(); as message) {
              <p class="form-error" role="alert">{{ message }}</p>
            }
            <button matButton="filled" [disabled]="sending()">Confirmer la commande</button>
          </aside>
        </form>
      }
    } @else {
      <app-load-state [loader]="cart" />
    }
  `,
})
export class Checkout {
  private readonly cartService = inject(CartService);
  private readonly orderService = inject(OrderService);
  private readonly router = inject(Router);

  protected readonly cart = new Loader(() => this.cartService.load());
  protected readonly form = inject(FormBuilder).nonNullable.group({
    shippingAddress: ['', [Validators.required, Validators.maxLength(255)]],
    shippingPostalCode: ['', [Validators.required, Validators.maxLength(20)]],
    shippingCity: ['', [Validators.required, Validators.maxLength(100)]],
    shippingCountry: [SHOP.country, [Validators.required, Validators.maxLength(100)]],
  });
  protected readonly sending = signal(false);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.cart.load();
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.sending.set(true);
    this.error.set(null);
    this.orderService.create(this.form.getRawValue()).subscribe({
      next: (order) => {
        this.cartService.clear();
        this.router.navigate(['/commande', order.id, 'confirmation'], { replaceUrl: true });
      },
      error: (error) => {
        this.sending.set(false);
        this.error.set(errorMessage(error));
        showFieldErrors(this.form, error);
      },
    });
  }
}
