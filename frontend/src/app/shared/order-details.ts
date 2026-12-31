import { CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { Order } from '../core/models';
import { OrderTimeline } from './order-timeline';

/** Suivi, articles et adresse d'une commande. Partagé par l'espace client et l'administration. */
@Component({
  selector: 'app-order-details',
  imports: [CurrencyPipe, OrderTimeline],
  template: `
    <section class="panel">
      <h2>Suivi</h2>
      <app-order-timeline [history]="order().history" />
    </section>
    <section class="panel">
      <h2>Articles</h2>
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Produit</th>
              <th class="num unit-price">Prix</th>
              <th class="num">Quantité</th>
              <th class="num">Sous-total</th>
            </tr>
          </thead>
          <tbody>
            @for (item of order().items; track item.id) {
              <tr>
                <td>{{ item.productName }}</td>
                <td class="num unit-price">{{ item.unitPrice | currency }}</td>
                <td class="num">{{ item.quantity }}</td>
                <td class="num">{{ item.subtotal | currency }}</td>
              </tr>
            }
          </tbody>
          <tfoot>
            <tr>
              <th>Total à payer à la livraison</th>
              <td class="unit-price"></td>
              <td></td>
              <td class="num">{{ order().totalAmount | currency }}</td>
            </tr>
          </tfoot>
        </table>
      </div>
    </section>
    <section class="panel">
      <h2>Adresse de livraison</h2>
      <address>
        {{ order().customerName }}<br />
        {{ order().shippingAddress }}<br />
        {{ order().shippingPostalCode }} {{ order().shippingCity }}<br />
        {{ order().shippingCountry }}
      </address>
    </section>
  `,
})
export class OrderDetails {
  readonly order = input.required<Order>();
}
