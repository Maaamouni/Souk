import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { ORDER_STATUS_LABELS } from '../../core/labels';
import { Loader } from '../../core/loader';
import { Order, OrderStatus } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { OrderService } from '../../core/order.service';
import { ConfirmService } from '../../shared/confirm.service';
import { LoadState } from '../../shared/load-state';
import { OrderDetails } from '../../shared/order-details';
import { StatusBadge } from '../../shared/status-badge';

@Component({
  selector: 'app-admin-order-detail',
  imports: [DatePipe, RouterLink, MatButtonModule, LoadState, OrderDetails, StatusBadge],
  template: `
    <a class="back" routerLink="/admin/commandes">← Commandes</a>
    @if (order.data(); as item) {
      <header class="page-head">
        <div>
          <h1>{{ item.reference }}</h1>
          <p class="muted">
            <a [routerLink]="['/admin/clients', item.customerId]">{{ item.customerName }}</a>
            ({{ item.customerEmail }}), le {{ item.createdAt | date: 'd MMMM y à HH:mm' }}
          </p>
        </div>
        <app-status-badge [status]="item.status" />
      </header>
      @if (item.nextStatuses.length > 0) {
        <section class="panel next-step">
          <h2>Faire avancer la commande</h2>
          <div class="actions">
            @for (status of item.nextStatuses; track status) {
              @if (status === 'CANCELLED') {
                <button matButton type="button" class="danger-text" [disabled]="saving()" (click)="cancel(item)">
                  Annuler la commande
                </button>
              } @else {
                <button matButton="filled" type="button" [disabled]="saving()" (click)="setStatus(item, status)">
                  Passer à « {{ labels[status] }} »
                </button>
              }
            }
          </div>
        </section>
      }
      <app-order-details [order]="item" />
    } @else {
      <app-load-state [loader]="order" />
    }
  `,
})
export class AdminOrderDetail implements OnInit {
  readonly id = input.required<string>();
  private readonly orderService = inject(OrderService);
  private readonly confirm = inject(ConfirmService);
  private readonly notify = inject(NotifyService);
  protected readonly labels = ORDER_STATUS_LABELS;
  protected readonly order = new Loader(() => this.orderService.get(this.id()));
  protected readonly saving = signal(false);

  ngOnInit(): void {
    this.order.load();
  }

  protected cancel(order: Order): void {
    this.confirm
      .ask('Annuler la commande ?', 'Les articles seront remis en stock. Cette action est définitive.', 'Annuler la commande')
      .subscribe(() => this.setStatus(order, 'CANCELLED'));
  }

  protected setStatus(order: Order, status: OrderStatus): void {
    this.saving.set(true);
    this.orderService.updateStatus(order.id, status).subscribe({
      next: (updated) => {
        this.saving.set(false);
        this.order.data.set(updated);
        this.notify.success(`Nouveau statut : ${ORDER_STATUS_LABELS[status]}.`);
      },
      error: (error) => {
        this.saving.set(false);
        this.notify.error(error);
        this.order.load();
      },
    });
  }
}
