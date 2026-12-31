import { DatePipe } from '@angular/common';
import { Component, inject, input, output, viewChild } from '@angular/core';
import { FormBuilder, FormGroupDirective, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { Ticket } from '../core/models';
import { Field } from './field';

/** Conversation d'une demande, avec la réponse en bas. Partagée par le client et l'administration. */
@Component({
  selector: 'app-ticket-thread',
  imports: [DatePipe, ReactiveFormsModule, MatButtonModule, Field],
  template: `
    <section class="panel">
      <ol class="thread">
        <li>
          <header>
            <strong>{{ ticket().customerName }}</strong>
            <time>{{ ticket().createdAt | date: 'd MMM y, HH:mm' }}</time>
          </header>
          <p>{{ ticket().message }}</p>
        </li>
        @for (reply of ticket().replies; track $index) {
          <li [class.from-support]="reply.fromSupport">
            <header>
              <strong>{{ reply.fromSupport ? 'Souk Six' : reply.authorName }}</strong>
              <time>{{ reply.createdAt | date: 'd MMM y, HH:mm' }}</time>
            </header>
            <p>{{ reply.message }}</p>
          </li>
        }
      </ol>
      @if (ticket().status === 'CLOSED') {
        <p class="muted">Cette demande est fermée. Elle n’accepte plus de réponse.</p>
      } @else {
        <form [formGroup]="form" (ngSubmit)="submit()">
          <app-field label="Votre réponse" [control]="form.controls.message" [multiline]="true" />
          <button matButton="filled" [disabled]="sending()">Envoyer la réponse</button>
        </form>
      }
    </section>
  `,
})
export class TicketThread {
  readonly ticket = input.required<Ticket>();
  readonly sending = input(false);
  readonly reply = output<string>();

  private readonly formDirective = viewChild(FormGroupDirective);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    message: ['', [Validators.required, Validators.maxLength(5000)]],
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.reply.emit(this.form.getRawValue().message);
  }

  /** Appelé par la page une fois la réponse enregistrée. Efface aussi l'état « envoyé », sinon le champ vide serait en erreur. */
  reset(): void {
    this.formDirective()?.resetForm();
  }
}
