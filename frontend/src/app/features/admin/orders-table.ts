import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { OrderSummary } from '../../core/models';
import { StatusBadge } from '../../shared/status-badge';

/** Tableau de commandes, utilisé par la liste des commandes et la fiche client. */
@Component({
  selector: 'app-orders-table',
  imports: [CurrencyPipe, DatePipe, RouterLink, StatusBadge],
  template: `
    <div class="table-scroll panel">
      <table>
        <thead>
          <tr>
            <th>Référence</th>
            <th>Client</th>
            <th>Date</th>
            <th>Statut</th>
            <th class="num">Total</th>
          </tr>
        </thead>
        <tbody>
          @for (order of orders(); track order.id) {
            <tr>
              <td><a [routerLink]="['/admin/commandes', order.id]">{{ order.reference }}</a></td>
              <td>{{ order.customerName }}</td>
              <td>{{ order.createdAt | date: 'd MMM y, HH:mm' }}</td>
              <td><app-status-badge [status]="order.status" /></td>
              <td class="num">{{ order.totalAmount | currency }}</td>
            </tr>
          } @empty {
            <tr>
              <td colspan="5" class="muted">Aucune commande trouvée.</td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class OrdersTable {
  readonly orders = input.required<OrderSummary[]>();
}
