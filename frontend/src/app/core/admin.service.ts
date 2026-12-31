import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DashboardSummary, Page, User } from './models';

/** Statistiques et gestion des clients. */
@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  dashboard(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>('/api/admin/dashboard/summary');
  }

  searchCustomers(search: string, page: number): Observable<Page<User>> {
    return this.http.get<Page<User>>('/api/admin/customers', { params: { search, page } });
  }

  getCustomer(id: string): Observable<User> {
    return this.http.get<User>(`/api/admin/customers/${id}`);
  }

  setCustomerActive(id: number, active: boolean): Observable<User> {
    return this.http.patch<User>(`/api/admin/customers/${id}/active`, { active });
  }
}
