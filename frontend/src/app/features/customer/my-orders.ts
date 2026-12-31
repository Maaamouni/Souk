import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { Loader } from '../../core/loader';
import { OrderService } from '../../core/order.service';
import { LoadState } from '../../shared/load-state';
import { StatusBadge } from '../../shared/status-badge';

@Component({
  selector: 'app-my-orders',
  imports: [CurrencyPipe, DatePipe, RouterLink, MatButtonModule, LoadState, StatusBadge],
  template: `
    <a class="back" routerLink="/compte">← Mon compte</a>
    <h1>Mes commandes</h1>
    @if (orders.data(); as list) {
      <ul class="card-list">
        @for (order of list; track order.id) {
          <li>
            <a [routerLink]="['/compte/commandes', order.id]">
              <strong>{{ order.reference }}</strong>
              <app-status-badge [status]="order.status" />
              <span class="muted">{{ order.createdAt | date: 'd MMMM y, HH:mm' }}</span>
              <span class="amount">{{ order.totalAmount | currency }}</span>
              <span class="products">
                @for (item of order.items; track item.id) {
                  <span>{{ item.quantity }} × {{ item.productName }}</span>
                }
              </span>
            </a>
          </li>
        } @empty {
          <li class="notice">
            <p>Vous n’avez pas encore commandé.</p>
            <a matButton="filled" routerLink="/produits">Voir les produits</a>
          </li>
        }
      </ul>
    } @else {
      <app-load-state [loader]="orders" />
    }
  `,
})
export class MyOrders {
  private readonly orderService = inject(OrderService);
  protected readonly orders = new Loader(() => this.orderService.listMine());

  constructor() {
    this.orders.load();
  }
}
