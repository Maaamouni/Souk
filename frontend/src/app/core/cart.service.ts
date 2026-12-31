import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Cart } from './models';

/** Panier du client. Les prix et totaux viennent toujours du serveur, jamais d'un calcul local. */
@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly http = inject(HttpClient);
  private readonly state = signal<Cart | null>(null);

  readonly cart = this.state.asReadonly();
  readonly count = computed(() => this.state()?.totalQuantity ?? 0);

  load(): Observable<Cart> {
    return this.keep(this.http.get<Cart>('/api/cart'));
  }

  add(productId: number, quantity: number): Observable<Cart> {
    return this.keep(this.http.post<Cart>('/api/cart/items', { productId, quantity }));
  }

  update(itemId: number, quantity: number): Observable<Cart> {
    return this.keep(this.http.patch<Cart>(`/api/cart/items/${itemId}`, { quantity }));
  }

  remove(itemId: number): Observable<Cart> {
    return this.keep(this.http.delete<Cart>(`/api/cart/items/${itemId}`));
  }

  /** Vide l'affichage local après une commande ou une déconnexion. */
  clear(): void {
    this.state.set(null);
  }

  private keep(request: Observable<Cart>): Observable<Cart> {
    return request.pipe(tap((cart) => this.state.set(cart)));
  }
}
