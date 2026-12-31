import { DatePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { ORDER_STATUS_LABELS } from '../core/labels';
import { OrderHistoryEntry, OrderStatus } from '../core/models';

const NORMAL_PATH: OrderStatus[] = ['PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED'];

/** Progression d'une commande. Une commande annulée montre les étapes franchies, puis l'annulation. */
@Component({
  selector: 'app-order-timeline',
  imports: [DatePipe],
  template: `
    <ol class="timeline">
      @for (step of steps(); track step.status) {
        <li
          [class.is-done]="step.date"
          [class.is-cancelled]="step.status === 'CANCELLED'"
          [attr.aria-current]="step.current ? 'step' : null"
        >
          <strong>{{ step.label }}</strong>
          <span>{{ step.date ? (step.date | date: 'd MMM, HH:mm') : 'À venir' }}</span>
        </li>
      }
    </ol>
  `,
})
export class OrderTimeline {
  readonly history = input.required<OrderHistoryEntry[]>();

  protected readonly steps = computed(() => {
    const dates = new Map(this.history().map((entry) => [entry.newStatus, entry.changedAt]));
    const current = this.history().at(-1)?.newStatus;
    const path = dates.has('CANCELLED') ? [...dates.keys()] : NORMAL_PATH;
    return path.map((status) => ({
      status,
      label: ORDER_STATUS_LABELS[status],
      date: dates.get(status),
      current: status === current,
    }));
  });
}
