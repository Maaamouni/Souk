import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { CartService } from '../../core/cart.service';
import { Loader } from '../../core/loader';
import { Product } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { ProductService } from '../../core/product.service';
import { LoadState } from '../../shared/load-state';
import { ProductImage } from '../../shared/product-image';
import { QuantityStepper } from '../../shared/quantity-stepper';

@Component({
  selector: 'app-product-detail',
  imports: [CurrencyPipe, RouterLink, MatButtonModule, LoadState, ProductImage, QuantityStepper],
  template: `
    <a class="back" routerLink="/produits">← Tous les produits</a>
    @if (product.data(); as item) {
      <article class="product-detail">
        <app-product-image [src]="item.imageUrl" [name]="item.name" />
        <div>
          <h1>{{ item.name }}</h1>
          <p class="price">{{ item.price | currency }}</p>
          <p class="description">{{ item.description }}</p>
          @if (item.stockQuantity > 0) {
            <p class="muted">{{ item.stockQuantity }} en stock</p>
            @if (!auth.isAdmin()) {
              <div class="buy">
                <app-quantity-stepper [value]="quantity()" [max]="item.stockQuantity" (valueChange)="quantity.set($event)" />
                <button matButton="filled" type="button" [disabled]="adding()" (click)="addToCart(item)">
                  Ajouter au panier
                </button>
              </div>
            }
          } @else {
            <p class="stock is-out">Ce produit est épuisé.</p>
          }
        </div>
      </article>
    } @else {
      <app-load-state [loader]="product" />
    }
  `,
})
export class ProductDetail implements OnInit {
  readonly id = input.required<string>();

  protected readonly auth = inject(AuthService);
  private readonly productService = inject(ProductService);
  private readonly cartService = inject(CartService);
  private readonly notify = inject(NotifyService);
  private readonly router = inject(Router);

  protected readonly product = new Loader(() => this.productService.get(this.id()));
  protected readonly quantity = signal(1);
  protected readonly adding = signal(false);

  ngOnInit(): void {
    this.product.load();
  }

  protected addToCart(product: Product): void {
    if (!this.auth.validToken()) {
      this.router.navigate(['/connexion'], { queryParams: { retour: this.router.url } });
      return;
    }
    this.adding.set(true);
    this.cartService.add(product.id, this.quantity()).subscribe({
      next: () => {
        this.adding.set(false);
        this.quantity.set(1);
        this.notify.success(`« ${product.name} » est dans votre panier.`);
      },
      error: (error) => {
        this.adding.set(false);
        this.notify.error(error);
      },
    });
  }
}
