import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Order, OrderStatus, OrderSummary, Page, ShippingAddress } from './models';

export interface OrderFilters {
  reference?: string;
  status?: OrderStatus | '';
  customerId?: number | string;
  page?: number;
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly http = inject(HttpClient);

  /** Seule l'adresse est envoyée : le serveur prend les articles dans le panier. */
  create(address: ShippingAddress): Observable<Order> {
    return this.http.post<Order>('/api/orders', address);
  }

  listMine(): Observable<OrderSummary[]> {
    return this.http.get<OrderSummary[]>('/api/orders/my');
  }

  getMine(id: string): Observable<Order> {
    return this.http.get<Order>(`/api/orders/my/${id}`);
  }

  cancelMine(id: number): Observable<Order> {
    return this.http.post<Order>(`/api/orders/my/${id}/cancel`, null);
  }

  /** Recherche admin. Les filtres vides ne sont pas envoyés. */
  search(filters: OrderFilters): Observable<Page<OrderSummary>> {
    return this.http.get<Page<OrderSummary>>('/api/admin/orders', { params: withoutEmpty(filters) });
  }

  get(id: string): Observable<Order> {
    return this.http.get<Order>(`/api/admin/orders/${id}`);
  }

  updateStatus(id: number, status: OrderStatus): Observable<Order> {
    return this.http.patch<Order>(`/api/admin/orders/${id}/status`, { status });
  }
}

export function withoutEmpty(filters: object): Record<string, string> {
  return Object.fromEntries(
    Object.entries(filters)
      .filter(([, value]) => value !== undefined && value !== '')
      .map(([key, value]) => [key, String(value)]),
  );
}
