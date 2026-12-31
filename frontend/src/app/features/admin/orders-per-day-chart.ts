import { DatePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';

/** Histogramme en HTML et CSS : une barre par jour, valeur au-dessus, date en dessous. */
@Component({
  selector: 'app-orders-per-day-chart',
  imports: [DatePipe],
  template: `
    <ol class="day-chart">
      @for (bar of bars(); track bar.day) {
        <li [title]="(bar.day | date: 'EEEE d MMMM') + ' : ' + bar.count + ' commande(s)'">
          <span class="value">{{ bar.count }}</span>
          <span class="column"><span class="bar" [style.height.%]="bar.percent"></span></span>
          <span class="day">{{ bar.day | date: 'EEE' }}<br />{{ bar.day | date: 'd' }}</span>
        </li>
      }
    </ol>
  `,
})
export class OrdersPerDayChart {
  readonly days = input.required<{ day: string; count: number }[]>();

  protected readonly bars = computed(() => {
    const max = Math.max(1, ...this.days().map((day) => day.count));
    return this.days().map((day) => ({ ...day, percent: (day.count / max) * 100 }));
  });
}
