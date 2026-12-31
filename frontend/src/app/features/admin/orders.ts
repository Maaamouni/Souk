import { Component, OnInit, inject, input } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { ORDER_STATUS_LABELS, toOptions } from '../../core/labels';
import { Loader } from '../../core/loader';
import { OrderStatus } from '../../core/models';
import { OrderFilters, OrderService } from '../../core/order.service';
import { LoadState } from '../../shared/load-state';
import { Pager } from '../../shared/pager';
import { OrdersTable } from './orders-table';

@Component({
  selector: 'app-admin-orders',
  imports: [MatButtonModule, LoadState, OrdersTable, Pager],
  template: `
    <h1>Commandes</h1>
    <form class="filters" (submit)="search($event, reference.value, status.value)">
      <label>Référence <input #reference type="search" placeholder="CMD-…" /></label>
      <label>
        Statut
        <select #status (change)="search($event, reference.value, status.value)">
          <option value="">Tous</option>
          @for (option of statuses; track option.value) {
            <option [value]="option.value" [selected]="option.value === statut()">{{ option.label }}</option>
          }
        </select>
      </label>
      <button matButton="outlined">Rechercher</button>
    </form>
    @if (orders.data(); as page) {
      <app-orders-table [orders]="page.content" />
      <app-pager [page]="page" (pageChange)="goTo($event)" />
    } @else {
      <app-load-state [loader]="orders" />
    }
  `,
})
export class AdminOrders implements OnInit {
  /** Statut présélectionné depuis le tableau de bord (paramètre d'URL). */
  readonly statut = input<string>();

  private readonly orderService = inject(OrderService);
  private filters: OrderFilters = {};
  protected readonly statuses = toOptions(ORDER_STATUS_LABELS);
  protected readonly orders = new Loader(() => this.orderService.search(this.filters));

  ngOnInit(): void {
    this.filters = { status: this.statut() as OrderStatus | undefined };
    this.orders.load();
  }

  protected search(event: Event, reference: string, status: string): void {
    event.preventDefault();
    this.filters = { reference, status: status as OrderStatus | '' };
    this.orders.load();
  }

  protected goTo(page: number): void {
    this.filters = { ...this.filters, page };
    this.orders.load();
  }
}
