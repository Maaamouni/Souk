import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { TICKET_CATEGORY_LABELS } from '../../core/labels';
import { Loader } from '../../core/loader';
import { SupportService } from '../../core/support.service';
import { LoadState } from '../../shared/load-state';
import { StatusBadge } from '../../shared/status-badge';

@Component({
  selector: 'app-my-tickets',
  imports: [DatePipe, RouterLink, MatButtonModule, LoadState, StatusBadge],
  template: `
    <a class="back" routerLink="/compte">← Mon compte</a>
    <header class="page-head">
      <h1>Mes demandes</h1>
      <a matButton="filled" routerLink="/compte/support/nouveau">Nouvelle demande</a>
    </header>
    @if (tickets.data(); as list) {
      <ul class="card-list">
        @for (ticket of list; track ticket.id) {
          <li>
            <a [routerLink]="['/compte/support', ticket.id]">
              <strong>{{ ticket.subject }}</strong>
              <app-status-badge [status]="ticket.status" />
              <span class="muted">{{ categories[ticket.category] }}, le {{ ticket.createdAt | date: 'd MMMM y' }}</span>
            </a>
          </li>
        } @empty {
          <li class="notice"><p>Vous n’avez envoyé aucune demande.</p></li>
        }
      </ul>
    } @else {
      <app-load-state [loader]="tickets" />
    }
  `,
})
export class MyTickets {
  private readonly supportService = inject(SupportService);
  protected readonly categories = TICKET_CATEGORY_LABELS;
  protected readonly tickets = new Loader(() => this.supportService.listMine());

  constructor() {
    this.tickets.load();
  }
}
