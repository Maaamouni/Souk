import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TICKET_CATEGORY_LABELS, TICKET_STATUS_LABELS, toOptions } from '../../core/labels';
import { Loader } from '../../core/loader';
import { TicketCategory, TicketStatus } from '../../core/models';
import { SupportService } from '../../core/support.service';
import { LoadState } from '../../shared/load-state';
import { Pager } from '../../shared/pager';
import { StatusBadge } from '../../shared/status-badge';

@Component({
  selector: 'app-admin-tickets',
  imports: [DatePipe, RouterLink, LoadState, Pager, StatusBadge],
  template: `
    <h1>Support</h1>
    <div class="filters">
      <label>
        Statut
        <select #status (change)="filter(status.value, category.value)">
          <option value="">Tous</option>
          @for (option of statuses; track option.value) {
            <option [value]="option.value">{{ option.label }}</option>
          }
        </select>
      </label>
      <label>
        Catégorie
        <select #category (change)="filter(status.value, category.value)">
          <option value="">Toutes</option>
          @for (option of categories; track option.value) {
            <option [value]="option.value">{{ option.label }}</option>
          }
        </select>
      </label>
    </div>
    @if (tickets.data(); as page) {
      <div class="table-scroll panel">
        <table>
          <thead>
            <tr>
              <th>Sujet</th>
              <th>Client</th>
              <th>Catégorie</th>
              <th>Date</th>
              <th>Statut</th>
            </tr>
          </thead>
          <tbody>
            @for (ticket of page.content; track ticket.id) {
              <tr>
                <td><a [routerLink]="['/admin/support', ticket.id]">{{ ticket.subject }}</a></td>
                <td>{{ ticket.customerName }}</td>
                <td>{{ categoryLabels[ticket.category] }}</td>
                <td>{{ ticket.createdAt | date: 'd MMM y' }}</td>
                <td><app-status-badge [status]="ticket.status" /></td>
              </tr>
            } @empty {
              <tr>
                <td colspan="5" class="muted">Aucune demande trouvée.</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      <app-pager [page]="page" (pageChange)="goTo($event)" />
    } @else {
      <app-load-state [loader]="tickets" />
    }
  `,
})
export class AdminTickets {
  private readonly supportService = inject(SupportService);
  private filters: { status?: TicketStatus | ''; category?: TicketCategory | ''; page?: number } = {};
  protected readonly statuses = toOptions(TICKET_STATUS_LABELS);
  protected readonly categories = toOptions(TICKET_CATEGORY_LABELS);
  protected readonly categoryLabels = TICKET_CATEGORY_LABELS;
  protected readonly tickets = new Loader(() => this.supportService.search(this.filters));

  constructor() {
    this.tickets.load();
  }

  protected filter(status: string, category: string): void {
    this.filters = { status: status as TicketStatus | '', category: category as TicketCategory | '' };
    this.tickets.load();
  }

  protected goTo(page: number): void {
    this.filters = { ...this.filters, page };
    this.tickets.load();
  }
}
