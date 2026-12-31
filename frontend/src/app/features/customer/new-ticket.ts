import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { Router, RouterLink } from '@angular/router';
import { errorMessage, showFieldErrors } from '../../core/api-error';
import { Option, TICKET_CATEGORY_LABELS, toOptions } from '../../core/labels';
import { Loader } from '../../core/loader';
import { TicketCategory } from '../../core/models';
import { OrderService } from '../../core/order.service';
import { SupportService } from '../../core/support.service';
import { Field } from '../../shared/field';

@Component({
  selector: 'app-new-ticket',
  imports: [ReactiveFormsModule, RouterLink, MatButtonModule, Field],
  template: `
    <a class="back" routerLink="/compte/support">← Mes demandes</a>
    <h1>Nouvelle demande</h1>
    <form class="panel narrow" [formGroup]="form" (ngSubmit)="submit()">
      <app-field label="Sujet" [control]="form.controls.subject" />
      <app-field label="Catégorie" [control]="form.controls.category" [options]="categoryOptions" />
      <app-field label="Commande concernée" [control]="form.controls.orderId" [options]="orderOptions()" />
      <app-field label="Message" [control]="form.controls.message" [multiline]="true" />
      @if (error(); as message) {
        <p class="form-error" role="alert">{{ message }}</p>
      }
      <button matButton="filled" [disabled]="sending()">Envoyer la demande</button>
    </form>
  `,
})
export class NewTicket implements OnInit {
  /** Id de commande présélectionné (paramètre d'URL). */
  readonly commande = input<string>();

  private readonly supportService = inject(SupportService);
  private readonly orderService = inject(OrderService);
  private readonly router = inject(Router);

  private readonly orders = new Loader(() => this.orderService.listMine());
  protected readonly categoryOptions = toOptions(TICKET_CATEGORY_LABELS);
  protected readonly orderOptions = computed<Option<number | null>[]>(() => [
    { value: null, label: 'Aucune' },
    ...(this.orders.data() ?? []).map((order) => ({ value: order.id, label: order.reference })),
  ]);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    subject: ['', [Validators.required, Validators.maxLength(150)]],
    category: ['ORDER' as TicketCategory, Validators.required],
    orderId: [null as number | null],
    message: ['', [Validators.required, Validators.maxLength(5000)]],
  });
  protected readonly sending = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.orders.load();
    if (this.commande()) {
      this.form.controls.orderId.setValue(Number(this.commande()));
    }
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.sending.set(true);
    this.error.set(null);
    this.supportService.create(this.form.getRawValue()).subscribe({
      next: (ticket) => this.router.navigate(['/compte/support', ticket.id]),
      error: (error) => {
        this.sending.set(false);
        this.error.set(errorMessage(error));
        showFieldErrors(this.form, error);
      },
    });
  }
}
