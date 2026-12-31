import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { Router, RouterLink } from '@angular/router';
import { errorMessage } from '../../core/api-error';
import { AuthService } from '../../core/auth.service';
import { homeFor } from '../../core/guards';
import { Field } from '../../shared/field';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, Field],
  template: `
    <section class="auth-page">
      <h1>Connexion</h1>
      @if (expiree()) {
        <p class="info">Votre session a expiré. Reconnectez-vous pour continuer.</p>
      }
      <form [formGroup]="form" (ngSubmit)="submit()">
        <app-field label="Email" type="email" autocomplete="email" [control]="form.controls.email" />
        <app-field label="Mot de passe" type="password" autocomplete="current-password" [control]="form.controls.password" />
        @if (error(); as message) {
          <p class="form-error" role="alert">{{ message }}</p>
        }
        <button matButton="filled" [disabled]="sending()">Se connecter</button>
      </form>
      <p>Pas encore de compte ? <a routerLink="/inscription" queryParamsHandling="preserve">Créer un compte</a></p>
    </section>
  `,
})
export class Login {
  /** Page à rouvrir après la connexion (paramètre d'URL). */
  readonly retour = input<string>();
  readonly expiree = input<string>();

  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });
  protected readonly sending = signal(false);
  protected readonly error = signal<string | null>(null);

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.sending.set(true);
    this.error.set(null);
    const { email, password } = this.form.getRawValue();
    this.auth.login(email, password).subscribe({
      next: () => this.router.navigateByUrl(this.retour() ?? homeFor(this.auth)),
      error: (error) => {
        this.sending.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
