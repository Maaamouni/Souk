import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { Observable, switchMap } from 'rxjs';
import { Loader } from '../../core/loader';
import { Product } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { ProductService } from '../../core/product.service';
import { ConfirmService } from '../../shared/confirm.service';
import { LoadState } from '../../shared/load-state';
import { ProductImage } from '../../shared/product-image';

const MAX_PRODUCTS = 6;

@Component({
  selector: 'app-admin-products',
  imports: [CurrencyPipe, RouterLink, MatButtonModule, LoadState, ProductImage],
  template: `
    @if (products.data(); as list) {
      <header class="page-head">
        <div>
          <h1>Produits</h1>
          <p class="muted">{{ list.length }} sur {{ max }}, inactifs compris</p>
        </div>
        @if (list.length < max) {
          <a matButton="filled" routerLink="/admin/produits/nouveau">Ajouter un produit</a>
        } @else {
          <p class="muted">Limite atteinte. Supprimez un produit pour en ajouter un autre.</p>
        }
      </header>
      <div class="table-scroll panel">
        <table>
          <thead>
            <tr>
              <th>Produit</th>
              <th class="num">Prix</th>
              <th class="num">Stock</th>
              <th>État</th>
              <th><span class="visually-hidden">Actions</span></th>
            </tr>
          </thead>
          <tbody>
            @for (product of list; track product.id) {
              <tr>
                <td>
                  <span class="product-cell">
                    <app-product-image [src]="product.imageUrl" [name]="product.name" />
                    <a [routerLink]="['/admin/produits', product.id]">{{ product.name }}</a>
                  </span>
                </td>
                <td class="num">{{ product.price | currency }}</td>
                <td class="num">
                  <input
                    class="stock-input"
                    type="number"
                    min="0"
                    step="1"
                    [attr.aria-label]="'Stock de ' + product.name"
                    [value]="product.stockQuantity"
                    (change)="saveStock(product, $event)"
                  />
                </td>
                <td>
                  <span class="badge" [attr.data-tone]="product.active ? 'done' : 'off'">
                    {{ product.active ? 'En vente' : 'Inactif' }}
                  </span>
                </td>
                <td class="row-actions">
                  <button matButton type="button" (click)="toggle(product)">
                    {{ product.active ? 'Désactiver' : 'Activer' }}
                  </button>
                  <button matButton type="button" class="danger-text" (click)="remove(product)">Supprimer</button>
                </td>
              </tr>
            } @empty {
              <tr>
                <td colspan="5" class="muted">Aucun produit. Ajoutez le premier.</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <h1>Produits</h1>
      <app-load-state [loader]="products" />
    }
  `,
})
export class AdminProducts {
  private readonly productService = inject(ProductService);
  private readonly confirm = inject(ConfirmService);
  private readonly notify = inject(NotifyService);
  protected readonly max = MAX_PRODUCTS;
  protected readonly products = new Loader(() => this.productService.listAll());

  constructor() {
    this.products.load();
  }

  protected toggle(product: Product): void {
    this.run(
      this.productService.setActive(product.id, !product.active),
      product.active ? 'Produit retiré de la vente.' : 'Produit remis en vente.',
    );
  }

  protected saveStock(product: Product, event: Event): void {
    const field = event.target as HTMLInputElement;
    if (!field.validity.valid || field.value === '') {
      field.value = String(product.stockQuantity);
      return;
    }
    this.run(this.productService.setStock(product.id, Number(field.value)), 'Stock enregistré.');
  }

  protected remove(product: Product): void {
    const deletion = this.confirm
      .ask(
        'Supprimer le produit ?',
        `« ${product.name} » disparaîtra du catalogue. Les commandes passées gardent son nom et son prix.`,
        'Supprimer',
      )
      .pipe(switchMap(() => this.productService.delete(product.id)));
    this.run(deletion, 'Produit supprimé.');
  }

  private run(request: Observable<unknown>, successMessage: string): void {
    request.subscribe({
      next: () => {
        this.notify.success(successMessage);
        this.products.load();
      },
      error: (error) => {
        this.notify.error(error);
        this.products.load();
      },
    });
  }
}
