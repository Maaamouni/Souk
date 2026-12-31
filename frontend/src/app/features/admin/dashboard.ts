import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../core/admin.service';
import { ORDER_STATUS_LABELS, toOptions } from '../../core/labels';
import { Loader } from '../../core/loader';
import { LoadState } from '../../shared/load-state';
import { OrdersPerDayChart } from './orders-per-day-chart';

@Component({
  selector: 'app-dashboard',
  imports: [CurrencyPipe, RouterLink, LoadState, OrdersPerDayChart],
  template: `
    <h1>Tableau de bord</h1>
    @if (summary.data(); as data) {
      <div class="stats">
        <div class="stat is-main">
          <span>Chiffre d’affaires livré</span>
          <strong>{{ data.totalRevenue | currency }}</strong>
        </div>
        <a class="stat" routerLink="/admin/commandes">
          <span>Commandes</span><strong>{{ data.totalOrders }}</strong>
        </a>
        <a class="stat" routerLink="/admin/clients">
          <span>Clients</span><strong>{{ data.totalCustomers }}</strong>
        </a>
        <a class="stat" routerLink="/admin/produits">
          <span>Produits</span><strong>{{ data.totalProducts }} sur 6</strong>
        </a>
        <a class="stat" routerLink="/admin/support">
          <span>Demandes à traiter</span><strong>{{ data.openTickets }}</strong>
        </a>
      </div>

      <div class="dashboard-grid">
        <section class="panel">
          <h2>Commandes des 7 derniers jours</h2>
          <app-orders-per-day-chart [days]="data.ordersPerDay" />
        </section>
        <section class="panel">
          <h2>Commandes par statut</h2>
          <ul class="status-bars">
            @for (row of statusRows(); track row.value) {
              <li>
                <a routerLink="/admin/commandes" [queryParams]="{ statut: row.value }">
                  <span>{{ row.label }}</span>
                  <span class="track"><span class="bar" [style.width.%]="row.percent"></span></span>
                  <strong>{{ row.count }}</strong>
                </a>
              </li>
            }
          </ul>
        </section>
        <section class="panel">
          <h2>Stock faible</h2>
          @for (product of data.lowStockProducts; track product.id) {
            <a class="row-link" [routerLink]="['/admin/produits', product.id]">
              <strong>{{ product.name }}</strong>
              <span>{{ product.stockQuantity === 0 ? 'Épuisé' : product.stockQuantity + ' en stock' }}</span>
            </a>
          } @empty {
            <p class="muted">Aucun produit à réapprovisionner.</p>
          }
        </section>
      </div>
    } @else {
      <app-load-state [loader]="summary" />
    }
  `,
})
export class Dashboard {
  private readonly adminService = inject(AdminService);
  protected readonly summary = new Loader(() => this.adminService.dashboard());

  protected readonly statusRows = computed(() => {
    const counts = this.summary.data()?.ordersByStatus;
    if (!counts) return [];
    const max = Math.max(1, ...Object.values(counts));
    return toOptions(ORDER_STATUS_LABELS).map((option) => ({
      ...option,
      count: counts[option.value],
      percent: (counts[option.value] / max) * 100,
    }));
  });

  constructor() {
    this.summary.load();
  }
}
