import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { AuthResponse, RegisterRequest, User } from './models';

const STORAGE_KEY = 'souk-six-session';

interface Session {
  token: string;
  expiresAt: number;
  user: User;
}

/** Session de l'utilisateur. Elle disparaît à la fermeture de l'onglet ou à l'expiration du jeton. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly session = signal<Session | null>(readStoredSession());

  readonly user = computed(() => this.session()?.user ?? null);
  readonly isCustomer = computed(() => this.user()?.role === 'CUSTOMER');
  readonly isAdmin = computed(() => this.user()?.role === 'ADMIN');

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/auth/register', request).pipe(tap((res) => this.open(res)));
  }

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>('/api/auth/login', { email, password })
      .pipe(tap((res) => this.open(res)));
  }

  updateProfile(firstName: string, lastName: string): Observable<User> {
    return this.http.put<User>('/api/users/me', { firstName, lastName }).pipe(
      tap((user) => {
        const session = this.session();
        if (session) {
          this.save({ ...session, user });
        }
      }),
    );
  }

  logout(): void {
    sessionStorage.removeItem(STORAGE_KEY);
    this.session.set(null);
  }

  /** Jeton encore valable, ou null. Une session expirée est fermée au passage. */
  validToken(): string | null {
    const session = this.session();
    if (session && session.expiresAt <= Date.now()) {
      this.logout();
      return null;
    }
    return session?.token ?? null;
  }

  private open(response: AuthResponse): void {
    this.save({
      token: response.token,
      expiresAt: Date.now() + response.expiresInSeconds * 1000,
      user: response.user,
    });
  }

  private save(session: Session): void {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    this.session.set(session);
  }
}

function readStoredSession(): Session | null {
  try {
    const session = JSON.parse(sessionStorage.getItem(STORAGE_KEY) ?? 'null') as Session | null;
    return session && session.expiresAt > Date.now() ? session : null;
  } catch {
    return null;
  }
}
