import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { showFieldErrors } from '../../core/api-error';
import { AuthService } from '../../core/auth.service';
import { NotifyService } from '../../core/notify.service';
import { Field } from '../../shared/field';

@Component({
  selector: 'app-profile',
  imports: [DatePipe, ReactiveFormsModule, RouterLink, MatButtonModule, Field],
  template: `
    <a class="back" routerLink="/compte">← Mon compte</a>
    <h1>Mon profil</h1>
    <section class="panel narrow">
      <dl class="facts">
        <dt>Email</dt>
        <dd>{{ auth.user()?.email }}</dd>
        <dt>Inscription</dt>
        <dd>{{ auth.user()?.createdAt | date: 'd MMMM y' }}</dd>
      </dl>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <app-field label="Prénom" autocomplete="given-name" [control]="form.controls.firstName" />
        <app-field label="Nom" autocomplete="family-name" [control]="form.controls.lastName" />
        <button matButton="filled" [disabled]="saving()">Enregistrer</button>
      </form>
    </section>
  `,
})
export class Profile {
  protected readonly auth = inject(AuthService);
  private readonly notify = inject(NotifyService);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    firstName: [this.auth.user()?.firstName ?? '', [Validators.required, Validators.maxLength(80)]],
    lastName: [this.auth.user()?.lastName ?? '', [Validators.required, Validators.maxLength(80)]],
  });
  protected readonly saving = signal(false);

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const { firstName, lastName } = this.form.getRawValue();
    this.auth.updateProfile(firstName, lastName).subscribe({
      next: () => {
        this.saving.set(false);
        this.notify.success('Profil enregistré.');
      },
      error: (error) => {
        this.saving.set(false);
        showFieldErrors(this.form, error);
        this.notify.error(error);
      },
    });
  }
}
