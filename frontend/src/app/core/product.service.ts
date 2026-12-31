import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Product, ProductRequest } from './models';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly http = inject(HttpClient);

  /** Produits en vente, visibles par tous. */
  list(): Observable<Product[]> {
    return this.http.get<Product[]>('/api/products');
  }

  get(id: number | string): Observable<Product> {
    return this.http.get<Product>(`/api/products/${id}`);
  }

  /** Tous les produits, y compris les inactifs (admin). */
  listAll(): Observable<Product[]> {
    return this.http.get<Product[]>('/api/admin/products');
  }

  create(product: ProductRequest): Observable<Product> {
    return this.http.post<Product>('/api/admin/products', product);
  }

  update(id: number | string, product: ProductRequest): Observable<Product> {
    return this.http.put<Product>(`/api/admin/products/${id}`, product);
  }

  setActive(id: number, active: boolean): Observable<Product> {
    return this.http.patch<Product>(`/api/admin/products/${id}/active`, { active });
  }

  setStock(id: number, stockQuantity: number): Observable<Product> {
    return this.http.patch<Product>(`/api/admin/products/${id}/stock`, { stockQuantity });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/admin/products/${id}`);
  }
}
