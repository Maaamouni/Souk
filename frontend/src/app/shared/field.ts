import { ChangeDetectionStrategy, ChangeDetectorRef, Component, effect, inject, input } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Option } from '../core/labels';

/** Champ de formulaire complet : libellé, saisie (texte, zone de texte ou liste) et message d'erreur. */
@Component({
  selector: 'app-field',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <mat-form-field appearance="outline">
      <mat-label>{{ label() }}</mat-label>
      @if (options(); as list) {
        <mat-select [formControl]="control()">
          @for (option of list; track option.value) {
            <mat-option [value]="option.value">{{ option.label }}</mat-option>
          }
        </mat-select>
      } @else if (multiline()) {
        <textarea matInput rows="5" [formControl]="control()"></textarea>
      } @else {
        <input
          matInput
          [type]="type()"
          [formControl]="control()"
          [attr.autocomplete]="autocomplete()"
          [attr.inputmode]="inputmode()"
        />
      }
      @if (hint(); as text) {
        <mat-hint>{{ text }}</mat-hint>
      }
      <mat-error>{{ errorText() }}</mat-error>
    </mat-form-field>
  `,
})
export class Field {
  readonly label = input.required<string>();
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  readonly control = input.required<FormControl<any>>();
  readonly type = input('text');
  readonly autocomplete = input<string>();
  readonly inputmode = input<string>();
  readonly multiline = input(false);
  readonly options = input<Option<unknown>[]>();
  readonly hint = input<string>();

  constructor() {
    // Le formulaire parent peut changer l'état du champ (envoi, erreur du serveur) : on suit ses événements.
    const changeDetector = inject(ChangeDetectorRef);
    effect((onCleanup) => {
      const subscription = this.control().events.subscribe(() => changeDetector.markForCheck());
      onCleanup(() => subscription.unsubscribe());
    });
  }

  protected errorText(): string {
    const errors = this.control().errors;
    if (!errors) return '';
    if (errors['server']) return errors['server'];
    if (errors['required']) return 'Ce champ est obligatoire.';
    if (errors['email']) return 'Cet email n’est pas valide.';
    if (errors['minlength']) return `${errors['minlength'].requiredLength} caractères minimum.`;
    if (errors['maxlength']) return `${errors['maxlength'].requiredLength} caractères maximum.`;
    if (errors['min']) return `La valeur minimale est ${errors['min'].min}.`;
    if (errors['mismatch']) return 'Les deux mots de passe sont différents.';
    return 'La valeur saisie n’est pas valide.';
  }
}
