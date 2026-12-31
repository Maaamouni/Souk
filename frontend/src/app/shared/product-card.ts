import { CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Product } from '../core/models';
import { ProductImage } from './product-image';

@Component({
  selector: 'app-product-card',
  imports: [CurrencyPipe, RouterLink, ProductImage],
  template: `
    <a class="product-card" [routerLink]="['/produits', product().id]">
      <app-product-image [src]="product().imageUrl" [name]="product().name" />
      <h3>{{ product().name }}</h3>
      <p class="price">{{ product().price | currency }}</p>
      @if (product().stockQuantity === 0) {
        <p class="stock is-out">Épuisé</p>
      } @else if (product().stockQuantity <= 5) {
        <p class="stock">Plus que {{ product().stockQuantity }} en stock</p>
      }
    </a>
  `,
})
export class ProductCard {
  readonly product = input.required<Product>();
}
