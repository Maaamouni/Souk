import { Component, computed, input, linkedSignal } from '@angular/core';

/** Image d'un produit, ou son initiale si l'adresse manque ou ne répond pas. */
@Component({
  selector: 'app-product-image',
  template: `
    @if (visibleSrc(); as url) {
      <img [src]="url" [alt]="name()" (error)="visibleSrc.set(null)" />
    } @else {
      <span class="image-fallback" role="img" [attr.aria-label]="name()">{{ initial() }}</span>
    }
  `,
})
export class ProductImage {
  readonly src = input.required<string | null>();
  readonly name = input.required<string>();
  protected readonly visibleSrc = linkedSignal(() => this.src() || null);
  protected readonly initial = computed(() => this.name().charAt(0).toUpperCase());
}
