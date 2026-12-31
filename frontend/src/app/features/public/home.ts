import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { Loader } from '../../core/loader';
import { ProductService } from '../../core/product.service';
import { LoadState } from '../../shared/load-state';
import { ProductCard } from '../../shared/product-card';
import { ProductImage } from '../../shared/product-image';

@Component({
  selector: 'app-home',
  imports: [RouterLink, MatButtonModule, LoadState, ProductCard, ProductImage],
  template: `
    <section class="hero">
      <div>
        <h1>Six objets.<br />Pas un de plus.</h1>
        <p>
          Une petite sélection pour la maison, plutôt qu’un catalogue sans fin. Vous commandez en ligne et vous payez à
          la livraison.
        </p>
        <a matButton="filled" routerLink="/produits">Voir les produits</a>
      </div>
      @if (products.data(); as list) {
        <div class="hero-mosaic" aria-hidden="true">
          @for (product of list; track product.id) {
            <app-product-image [src]="product.imageUrl" [name]="product.name" />
          }
        </div>
      }
    </section>

    <section>
      <h2>La sélection</h2>
      @if (products.data(); as list) {
        <div class="product-grid">
          @for (product of list; track product.id) {
            <app-product-card [product]="product" />
          } @empty {
            <p class="notice">Aucun produit en vente pour le moment.</p>
          }
        </div>
      } @else {
        <app-load-state [loader]="products" />
      }
    </section>
  `,
})
export class Home {
  private readonly productService = inject(ProductService);
  protected readonly products = new Loader(() => this.productService.list());

  constructor() {
    this.products.load();
  }
}
