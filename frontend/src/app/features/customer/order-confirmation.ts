import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, input } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { Loader } from '../../core/loader';
import { OrderService } from '../../core/order.service';
import { LoadState } from '../../shared/load-state';

@Component({
  selector: 'app-order-confirmation',
  imports: [CurrencyPipe, RouterLink, MatButtonModule, LoadState],
  template: `
    @if (order.data(); as item) {
      <section class="confirmation">
        <h1>Merci, votre commande est enregistrée</h1>
        <p class="reference">{{ item.reference }}</p>
        <p>
          Vous paierez <strong>{{ item.totalAmount | currency }}</strong> à la livraison, à
          {{ item.shippingCity }}. Gardez cette référence : elle permet de retrouver votre commande.
        </p>
        <a matButton="filled" [routerLink]="['/compte/commandes', item.id]">Suivre ma commande</a>
        <a matButton routerLink="/">Retour à l’accueil</a>
      </section>
    } @else {
      <app-load-state [loader]="order" />
    }
  `,
})
export class OrderConfirmation implements OnInit {
  readonly id = input.required<string>();
  private readonly orderService = inject(OrderService);
  protected readonly order = new Loader(() => this.orderService.getMine(this.id()));

  ngOnInit(): void {
    this.order.load();
  }
}
