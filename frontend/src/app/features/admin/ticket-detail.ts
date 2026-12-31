import { Component, OnInit, inject, input, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TICKET_CATEGORY_LABELS, TICKET_STATUS_LABELS, toOptions } from '../../core/labels';
import { Loader } from '../../core/loader';
import { TicketStatus } from '../../core/models';
import { NotifyService } from '../../core/notify.service';
import { SupportService } from '../../core/support.service';
import { LoadState } from '../../shared/load-state';
import { StatusBadge } from '../../shared/status-badge';
import { TicketThread } from '../../shared/ticket-thread';

@Component({
  selector: 'app-admin-ticket-detail',
  imports: [RouterLink, LoadState, StatusBadge, TicketThread],
  template: `
    <a class="back" routerLink="/admin/support">← Support</a>
    @if (ticket.data(); as item) {
      <header class="page-head">
        <div>
          <h1>{{ item.subject }}</h1>
          <p class="muted">
            <a [routerLink]="['/admin/clients', item.customerId]">{{ item.customerName }}</a>
            ({{ item.customerEmail }}) · {{ categories[item.category] }}
            @if (item.orderId) {
              · <a [routerLink]="['/admin/commandes', item.orderId]">commande {{ item.orderReference }}</a>
            }
          </p>
        </div>
        <app-status-badge [status]="item.status" />
      </header>
      @if (item.status !== 'CLOSED') {
        <div class="filters">
          <label>
            Changer le statut
            <select #status (change)="setStatus(status.value)">
              @for (option of statuses; track option.value) {
                <option [value]="option.value" [selected]="option.value === item.status">{{ option.label }}</option>
              }
            </select>
          </label>
        </div>
      }
      <app-ticket-thread [ticket]="item" [sending]="sending()" (reply)="reply($event)" />
    } @else {
      <app-load-state [loader]="ticket" />
    }
  `,
})
export class AdminTicketDetail implements OnInit {
  readonly id = input.required<string>();
  private readonly supportService = inject(SupportService);
  private readonly notify = inject(NotifyService);
  private readonly thread = viewChild(TicketThread);
  protected readonly categories = TICKET_CATEGORY_LABELS;
  protected readonly statuses = toOptions(TICKET_STATUS_LABELS);
  protected readonly ticket = new Loader(() => this.supportService.get(this.id()));
  protected readonly sending = signal(false);

  ngOnInit(): void {
    this.ticket.load();
  }

  protected reply(message: string): void {
    this.sending.set(true);
    this.supportService.reply(this.id(), message).subscribe({
      next: (updated) => {
        this.sending.set(false);
        this.thread()?.reset();
        this.ticket.data.set(updated);
      },
      error: (error) => {
        this.sending.set(false);
        this.notify.error(error);
      },
    });
  }

  protected setStatus(status: string): void {
    this.supportService.updateStatus(this.id(), status as TicketStatus).subscribe({
      next: (updated) => {
        this.ticket.data.set(updated);
        this.notify.success(`Nouveau statut : ${TICKET_STATUS_LABELS[updated.status]}.`);
      },
      error: (error) => {
        this.notify.error(error);
        this.ticket.load();
      },
    });
  }
}
