import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { Loader } from '../../core/loader';
import { OrderService } from '../../core/order.service';
import { LoadState } from '../../shared/load-state';
import { StatusBadge } from '../../shared/status-badge';

@Component({
  selector: 'app-account',
  imports: [CurrencyPipe, DatePipe, RouterLink, LoadState, StatusBadge],
  template: `
    <h1>Bonjour {{ auth.user()?.firstName }}</h1>
    <nav class="account-links" aria-label="Mon compte">
      <a routerLink="/compte/commandes"><strong>Mes commandes</strong><span>Suivre ou annuler une commande</span></a>
      <a routerLink="/compte/support"><strong>Mes demandes</strong><span>Écrire à la boutique</span></a>
      <a routerLink="/compte/profil"><strong>Mon profil</strong><span>Modifier mon nom</span></a>
    </nav>
    <section class="panel">
      <h2>Dernière commande</h2>
      @if (orders.data()) {
        @if (latest(); as order) {
          <a class="row-link" [routerLink]="['/compte/commandes', order.id]">
            <strong>{{ order.reference }}</strong>
            <span>{{ order.createdAt | date: 'd MMMM y' }}</span>
            <span>{{ order.totalAmount | currency }}</span>
            <app-status-badge [status]="order.status" />
          </a>
        } @else {
          <p>Vous n’avez pas encore commandé. <a routerLink="/produits">Voir les produits</a></p>
        }
      } @else {
        <app-load-state [loader]="orders" />
      }
    </section>
  `,
})
export class Account {
  protected readonly auth = inject(AuthService);
  private readonly orderService = inject(OrderService);
  protected readonly orders = new Loader(() => this.orderService.listMine());
  protected readonly latest = computed(() => this.orders.data()?.[0]);

  constructor() {
    this.orders.load();
  }
}
