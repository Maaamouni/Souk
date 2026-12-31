import { Component, input, output } from '@angular/core';

/** Boutons − et +, bornés entre 1 et le stock disponible. */
@Component({
  selector: 'app-quantity-stepper',
  template: `
    <div class="stepper" role="group" aria-label="Quantité">
      <button
        type="button"
        aria-label="Diminuer la quantité"
        [disabled]="disabled() || value() <= 1"
        (click)="valueChange.emit(value() - 1)"
      >
        −
      </button>
      <span aria-live="polite">{{ value() }}</span>
      <button
        type="button"
        aria-label="Augmenter la quantité"
        [disabled]="disabled() || value() >= max()"
        (click)="valueChange.emit(value() + 1)"
      >
        +
      </button>
    </div>
  `,
})
export class QuantityStepper {
  readonly value = input.required<number>();
  readonly max = input.required<number>();
  readonly disabled = input(false);
  readonly valueChange = output<number>();
}
