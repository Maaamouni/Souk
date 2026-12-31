import { Component, OnInit, inject, input, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TICKET_CATEGORY_LABELS } from '../../core/labels';
import { Loader } from '../../core/loader';
import { NotifyService } from '../../core/notify.service';
import { SupportService } from '../../core/support.service';
import { LoadState } from '../../shared/load-state';
import { StatusBadge } from '../../shared/status-badge';
import { TicketThread } from '../../shared/ticket-thread';

@Component({
  selector: 'app-my-ticket-detail',
  imports: [RouterLink, LoadState, StatusBadge, TicketThread],
  template: `
    <a class="back" routerLink="/compte/support">← Mes demandes</a>
    @if (ticket.data(); as item) {
      <header class="page-head">
        <div>
          <h1>{{ item.subject }}</h1>
          <p class="muted">
            {{ categories[item.category] }}
            @if (item.orderId) {
              · <a [routerLink]="['/compte/commandes', item.orderId]">commande {{ item.orderReference }}</a>
            }
          </p>
        </div>
        <app-status-badge [status]="item.status" />
      </header>
      <app-ticket-thread [ticket]="item" [sending]="sending()" (reply)="reply($event)" />
    } @else {
      <app-load-state [loader]="ticket" />
    }
  `,
})
export class MyTicketDetail implements OnInit {
  readonly id = input.required<string>();
  private readonly supportService = inject(SupportService);
  private readonly notify = inject(NotifyService);
  private readonly thread = viewChild(TicketThread);
  protected readonly categories = TICKET_CATEGORY_LABELS;
  protected readonly ticket = new Loader(() => this.supportService.getMine(this.id()));
  protected readonly sending = signal(false);

  ngOnInit(): void {
    this.ticket.load();
  }

  protected reply(message: string): void {
    this.sending.set(true);
    this.supportService.replyMine(this.id(), message).subscribe({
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
}
