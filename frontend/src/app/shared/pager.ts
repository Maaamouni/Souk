import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { Page } from '../core/models';

@Component({
  selector: 'app-pager',
  imports: [MatButtonModule],
  template: `
    @if (page().totalPages > 1) {
      <nav class="pager" aria-label="Pagination">
        <button matButton type="button" [disabled]="page().page === 0" (click)="pageChange.emit(page().page - 1)">
          Précédent
        </button>
        <span>Page {{ page().page + 1 }} sur {{ page().totalPages }}</span>
        <button
          matButton
          type="button"
          [disabled]="page().page + 1 >= page().totalPages"
          (click)="pageChange.emit(page().page + 1)"
        >
          Suivant
        </button>
      </nav>
    }
  `,
})
export class Pager {
  readonly page = input.required<Page<unknown>>();
  readonly pageChange = output<number>();
}
