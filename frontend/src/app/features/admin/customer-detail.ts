import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../core/admin.service';
import { Loader } from '../../core/loader';
import { User } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { OrderService } from '../../core/order.service';
import { LoadState } from '../../shared/load-state';
import { Pager } from '../../shared/pager';
import { OrdersTable } from './orders-table';

@Component({
  selector: 'app-customer-detail',
  imports: [DatePipe, RouterLink, MatButtonModule, LoadState, OrdersTable, Pager],
  template: `
    <a class="back" routerLink="/admin/clients">← Clients</a>
    @if (customer.data(); as user) {
      <header class="page-head">
        <div>
          <h1>{{ user.firstName }} {{ user.lastName }}</h1>
          <p class="muted">{{ user.email }}, inscription le {{ user.createdAt | date: 'd MMMM y' }}</p>
        </div>
        <span class="badge" [attr.data-tone]="user.active ? 'done' : 'off'">
          {{ user.active ? 'Actif' : 'Désactivé' }}
        </span>
        <button matButton="outlined" type="button" (click)="toggle(user)">
          {{ user.active ? 'Désactiver le compte' : 'Réactiver le compte' }}
        </button>
      </header>
      <h2>Commandes</h2>
      @if (orders.data(); as page) {
        <app-orders-table [orders]="page.content" />
        <app-pager [page]="page" (pageChange)="goTo($event)" />
      } @else {
        <app-load-state [loader]="orders" />
      }
    } @else {
      <app-load-state [loader]="customer" />
    }
  `,
})
export class CustomerDetail implements OnInit {
  readonly id = input.required<string>();
  private readonly adminService = inject(AdminService);
  private readonly orderService = inject(OrderService);
  private readonly notify = inject(NotifyService);
  private readonly page = signal(0);
  protected readonly customer = new Loader(() => this.adminService.getCustomer(this.id()));
  protected readonly orders = new Loader(() =>
    this.orderService.search({ customerId: this.id(), page: this.page() }),
  );

  ngOnInit(): void {
    this.customer.load();
    this.orders.load();
  }

  protected goTo(page: number): void {
    this.page.set(page);
    this.orders.load();
  }

  protected toggle(user: User): void {
    this.adminService.setCustomerActive(user.id, !user.active).subscribe({
      next: (updated) => {
        this.customer.data.set(updated);
        this.notify.success(updated.active ? 'Compte réactivé.' : 'Compte désactivé.');
      },
      error: (error) => this.notify.error(error),
    });
  }
}
