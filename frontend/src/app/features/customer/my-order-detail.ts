import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, input } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { Loader } from '../../core/loader';
import { Order } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { OrderService } from '../../core/order.service';
import { ConfirmService } from '../../shared/confirm.service';
import { LoadState } from '../../shared/load-state';
import { OrderDetails } from '../../shared/order-details';
import { StatusBadge } from '../../shared/status-badge';

@Component({
  selector: 'app-my-order-detail',
  imports: [DatePipe, RouterLink, MatButtonModule, LoadState, OrderDetails, StatusBadge],
  template: `
    <a class="back" routerLink="/compte/commandes">← Mes commandes</a>
    @if (order.data(); as item) {
      <header class="page-head">
        <div>
          <h1>{{ item.reference }}</h1>
          <p class="muted">Passée le {{ item.createdAt | date: 'd MMMM y à HH:mm' }}</p>
        </div>
        <app-status-badge [status]="item.status" />
      </header>
      <app-order-details [order]="item" />
      <div class="actions">
        <a matButton="outlined" routerLink="/compte/support/nouveau" [queryParams]="{ commande: item.id }">
          Demander de l’aide
        </a>
        @if (item.status === 'PENDING') {
          <button matButton type="button" class="danger-text" (click)="cancel(item)">Annuler la commande</button>
        }
      </div>
    } @else {
      <app-load-state [loader]="order" />
    }
  `,
})
export class MyOrderDetail implements OnInit {
  readonly id = input.required<string>();
  private readonly orderService = inject(OrderService);
  private readonly confirm = inject(ConfirmService);
  private readonly notify = inject(NotifyService);
  protected readonly order = new Loader(() => this.orderService.getMine(this.id()));

  ngOnInit(): void {
    this.order.load();
  }

  protected cancel(order: Order): void {
    this.confirm
      .ask('Annuler la commande ?', `La commande ${order.reference} sera annulée définitivement.`, 'Annuler la commande')
      .pipe(switchMap(() => this.orderService.cancelMine(order.id)))
      .subscribe({
        next: (updated) => {
          this.order.data.set(updated);
          this.notify.success('Commande annulée.');
        },
        error: (error) => {
          this.notify.error(error);
          this.order.load();
        },
      });
  }
}
