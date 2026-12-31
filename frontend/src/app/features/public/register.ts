import { Component, inject, input, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { Router, RouterLink } from '@angular/router';
import { errorMessage, showFieldErrors } from '../../core/api-error';
import { AuthService } from '../../core/auth.service';
import { Field } from '../../shared/field';

/** Compare la confirmation au mot de passe du même formulaire. */
function sameAsPassword(control: AbstractControl): ValidationErrors | null {
  return control.value === control.parent?.get('password')?.value ? null : { mismatch: true };
}

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, Field],
  template: `
    <section class="auth-page">
      <h1>Créer un compte</h1>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <app-field label="Prénom" autocomplete="given-name" [control]="form.controls.firstName" />
        <app-field label="Nom" autocomplete="family-name" [control]="form.controls.lastName" />
        <app-field label="Email" type="email" autocomplete="email" [control]="form.controls.email" />
        <app-field
          label="Mot de passe"
          type="password"
          autocomplete="new-password"
          hint="8 caractères minimum"
          [control]="form.controls.password"
        />
        <app-field
          label="Confirmer le mot de passe"
          type="password"
          autocomplete="new-password"
          [control]="form.controls.passwordConfirmation"
        />
        @if (error(); as message) {
          <p class="form-error" role="alert">{{ message }}</p>
        }
        <button matButton="filled" [disabled]="sending()">Créer mon compte</button>
      </form>
      <p>Déjà inscrit ? <a routerLink="/connexion" queryParamsHandling="preserve">Se connecter</a></p>
    </section>
  `,
})
export class Register {
  readonly retour = input<string>();

  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(80)]],
    lastName: ['', [Validators.required, Validators.maxLength(80)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    passwordConfirmation: ['', [Validators.required, sameAsPassword]],
  });
  protected readonly sending = signal(false);
  protected readonly error = signal<string | null>(null);

  protected submit(): void {
    // Le mot de passe a pu changer après la saisie de la confirmation.
    this.form.controls.passwordConfirmation.updateValueAndValidity();
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.sending.set(true);
    this.error.set(null);
    this.auth.register(this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl(this.retour() ?? '/compte'),
      error: (error) => {
        this.sending.set(false);
        this.error.set(errorMessage(error));
        showFieldErrors(this.form, error);
      },
    });
  }
}
