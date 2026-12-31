import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../core/admin.service';
import { Loader } from '../../core/loader';
import { LoadState } from '../../shared/load-state';
import { Pager } from '../../shared/pager';

@Component({
  selector: 'app-customers',
  imports: [DatePipe, RouterLink, MatButtonModule, LoadState, Pager],
  template: `
    <h1>Clients</h1>
    <form class="filters" (submit)="search($event, field.value)">
      <label>Nom ou email <input #field type="search" [value]="query()" /></label>
      <button matButton="outlined">Rechercher</button>
    </form>
    @if (customers.data(); as page) {
      <div class="table-scroll panel">
        <table>
          <thead>
            <tr>
              <th>Nom</th>
              <th>Email</th>
              <th>Inscription</th>
              <th>Compte</th>
            </tr>
          </thead>
          <tbody>
            @for (customer of page.content; track customer.id) {
              <tr>
                <td>
                  <a [routerLink]="['/admin/clients', customer.id]">{{ customer.firstName }} {{ customer.lastName }}</a>
                </td>
                <td>{{ customer.email }}</td>
                <td>{{ customer.createdAt | date: 'd MMM y' }}</td>
                <td>
                  <span class="badge" [attr.data-tone]="customer.active ? 'done' : 'off'">
                    {{ customer.active ? 'Actif' : 'Désactivé' }}
                  </span>
                </td>
              </tr>
            } @empty {
              <tr>
                <td colspan="4" class="muted">Aucun client trouvé.</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      <app-pager [page]="page" (pageChange)="goTo($event)" />
    } @else {
      <app-load-state [loader]="customers" />
    }
  `,
})
export class Customers {
  private readonly adminService = inject(AdminService);
  protected readonly query = signal('');
  private readonly page = signal(0);
  protected readonly customers = new Loader(() => this.adminService.searchCustomers(this.query(), this.page()));

  constructor() {
    this.customers.load();
  }

  protected search(event: Event, query: string): void {
    event.preventDefault();
    this.query.set(query);
    this.goTo(0);
  }

  protected goTo(page: number): void {
    this.page.set(page);
    this.customers.load();
  }
}
