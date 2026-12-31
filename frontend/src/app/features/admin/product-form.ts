import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { Router, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { errorMessage, showFieldErrors } from '../../core/api-error';
import { Loader } from '../../core/loader';
import { Product } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { ProductService } from '../../core/product.service';
import { Field } from '../../shared/field';
import { LoadState } from '../../shared/load-state';
import { ProductImage } from '../../shared/product-image';

/** Création (sans id) ou modification (avec id) d'un produit. */
@Component({
  selector: 'app-product-form',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, MatCheckboxModule, Field, LoadState, ProductImage],
  template: `
    <a class="back" routerLink="/admin/produits">← Produits</a>
    <h1>{{ id() ? 'Modifier le produit' : 'Nouveau produit' }}</h1>
    @if (!id() || product.data()) {
      <form class="panel product-form" [formGroup]="form" (ngSubmit)="submit()">
        <div>
          <app-field label="Nom" [control]="form.controls.name" />
          <app-field label="Description" [control]="form.controls.description" [multiline]="true" />
          <div class="field-row">
            <app-field label="Prix (MAD)" inputmode="decimal" [control]="form.controls.price" />
            <app-field label="Stock" inputmode="numeric" [control]="form.controls.stockQuantity" />
          </div>
          <app-field
            label="Adresse de l’image"
            hint="https://… ou /images/products/…"
            [control]="form.controls.imageUrl"
          />
          <mat-checkbox formControlName="active">En vente</mat-checkbox>
          @if (error(); as message) {
            <p class="form-error" role="alert">{{ message }}</p>
          }
          <button matButton="filled" [disabled]="saving()">Enregistrer</button>
        </div>
        <app-product-image [src]="form.controls.imageUrl.value" [name]="form.controls.name.value || '?'" />
      </form>
    } @else {
      <app-load-state [loader]="product" />
    }
  `,
})
export class ProductForm implements OnInit {
  readonly id = input<string>();

  private readonly productService = inject(ProductService);
  private readonly notify = inject(NotifyService);
  private readonly router = inject(Router);

  /** La liste admin contient aussi les produits inactifs, absents du catalogue public. */
  protected readonly product = new Loader(() =>
    this.productService.listAll().pipe(
      map((products) => {
        const product = products.find((item) => String(item.id) === this.id());
        if (!product) throw new Error('Produit introuvable');
        this.fill(product);
        return product;
      }),
    ),
  );
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(120)]],
    description: ['', [Validators.required, Validators.maxLength(5000)]],
    price: ['', [Validators.required, Validators.pattern(/^\d{1,8}([.,]\d{1,2})?$/)]],
    stockQuantity: ['0', [Validators.required, Validators.pattern(/^\d{1,9}$/)]],
    imageUrl: ['', [Validators.maxLength(500), Validators.pattern(/^(https?:\/\/|\/)\S+$/)]],
    active: [true],
  });
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    if (this.id()) {
      this.product.load();
    }
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set(null);
    const value = this.form.getRawValue();
    const request = {
      ...value,
      price: Number(value.price.replace(',', '.')),
      stockQuantity: Number(value.stockQuantity),
    };
    const id = this.id();
    (id ? this.productService.update(id, request) : this.productService.create(request)).subscribe({
      next: () => {
        this.notify.success('Produit enregistré.');
        this.router.navigateByUrl('/admin/produits');
      },
      error: (error) => {
        this.saving.set(false);
        this.error.set(errorMessage(error));
        showFieldErrors(this.form, error);
      },
    });
  }

  private fill(product: Product): void {
    this.form.setValue({
      name: product.name,
      description: product.description,
      price: String(product.price),
      stockQuantity: String(product.stockQuantity),
      imageUrl: product.imageUrl ?? '',
      active: product.active,
    });
  }
}
