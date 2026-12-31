import { Component, inject } from '@angular/core';
import { Loader } from '../../core/loader';
import { ProductService } from '../../core/product.service';
import { LoadState } from '../../shared/load-state';
import { ProductCard } from '../../shared/product-card';

@Component({
  selector: 'app-catalog',
  imports: [LoadState, ProductCard],
  template: `
    <h1>Nos produits</h1>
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
  `,
})
export class Catalog {
  private readonly productService = inject(ProductService);
  protected readonly products = new Loader(() => this.productService.list());

  constructor() {
    this.products.load();
  }
}
