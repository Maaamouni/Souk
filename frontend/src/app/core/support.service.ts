import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CreateTicketRequest, Page, Ticket, TicketCategory, TicketStatus, TicketSummary } from './models';
import { withoutEmpty } from './order.service';

@Injectable({ providedIn: 'root' })
export class SupportService {
  private readonly http = inject(HttpClient);

  create(request: CreateTicketRequest): Observable<Ticket> {
    return this.http.post<Ticket>('/api/support/tickets', request);
  }

  listMine(): Observable<TicketSummary[]> {
    return this.http.get<TicketSummary[]>('/api/support/tickets/my');
  }

  getMine(id: string): Observable<Ticket> {
    return this.http.get<Ticket>(`/api/support/tickets/my/${id}`);
  }

  replyMine(id: string, message: string): Observable<Ticket> {
    return this.http.post<Ticket>(`/api/support/tickets/my/${id}/replies`, { message });
  }

  search(filters: {
    status?: TicketStatus | '';
    category?: TicketCategory | '';
    page?: number;
  }): Observable<Page<TicketSummary>> {
    return this.http.get<Page<TicketSummary>>('/api/admin/support/tickets', { params: withoutEmpty(filters) });
  }

  get(id: string): Observable<Ticket> {
    return this.http.get<Ticket>(`/api/admin/support/tickets/${id}`);
  }

  reply(id: string, message: string): Observable<Ticket> {
    return this.http.post<Ticket>(`/api/admin/support/tickets/${id}/replies`, { message });
  }

  updateStatus(id: string, status: TicketStatus): Observable<Ticket> {
    return this.http.patch<Ticket>(`/api/admin/support/tickets/${id}/status`, { status });
  }
}
