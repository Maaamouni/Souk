import { Component, computed, input } from '@angular/core';
import { ORDER_STATUS_LABELS, TICKET_STATUS_LABELS } from '../core/labels';
import { OrderStatus, TicketStatus } from '../core/models';

const LABELS: Record<OrderStatus | TicketStatus, string> = { ...ORDER_STATUS_LABELS, ...TICKET_STATUS_LABELS };

const TONES: Record<OrderStatus | TicketStatus, 'wait' | 'progress' | 'done' | 'off'> = {
  PENDING: 'wait',
  CONFIRMED: 'progress',
  PROCESSING: 'progress',
  SHIPPED: 'progress',
  DELIVERED: 'done',
  CANCELLED: 'off',
  OPEN: 'wait',
  IN_PROGRESS: 'progress',
  WAITING_FOR_CUSTOMER: 'wait',
  RESOLVED: 'done',
  CLOSED: 'off',
};

/** Statut d'une commande ou d'une demande. Le texte porte l'information, la couleur l'appuie. */
@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [attr.data-tone]="tone()">{{ label() }}</span>`,
})
export class StatusBadge {
  readonly status = input.required<OrderStatus | TicketStatus>();
  protected readonly label = computed(() => LABELS[this.status()]);
  protected readonly tone = computed(() => TONES[this.status()]);
}
