import { HttpClient } from '@angular/common/http';
import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { loginAs, setup } from '../../testing/setup';
import { AuthService } from './auth.service';
import { adminGuard, customerGuard, guestGuard } from './guards';

describe('Authentification', () => {
  let http: HttpTestingController;

  beforeEach(() => (http = setup()));
  afterEach(() => http.verify());

  const run = (guard: typeof adminGuard, url: string) => {
    const result = TestBed.runInInjectionContext(() =>
      guard({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot),
    );
    return result instanceof UrlTree ? result.toString() : result;
  };

  it('ouvre puis ferme la session', () => {
    const auth = TestBed.inject(AuthService);
    loginAs('CUSTOMER');
    expect(auth.isCustomer()).toBe(true);
    auth.logout();
    expect(auth.user()).toBeNull();
    expect(sessionStorage.length).toBe(0);
  });

  it('ferme une session expirée', () => {
    loginAs('CUSTOMER', -1);
    const auth = TestBed.inject(AuthService);
    expect(auth.validToken()).toBeNull();
    expect(auth.user()).toBeNull();
  });

  it('ajoute le jeton aux appels de l’API', () => {
    loginAs('CUSTOMER');
    TestBed.inject(HttpClient).get('/api/cart').subscribe();
    expect(http.expectOne('/api/cart').request.headers.get('Authorization')).toBe('Bearer jeton');
  });

  it('renvoie vers la connexion quand le serveur répond 401', () => {
    loginAs('CUSTOMER');
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    TestBed.inject(HttpClient).get('/api/cart').subscribe({ error: () => undefined });
    http.expectOne('/api/cart').flush(null, { status: 401, statusText: 'Unauthorized' });
    expect(TestBed.inject(AuthService).user()).toBeNull();
    expect(navigate).toHaveBeenCalledWith(['/connexion'], expect.anything());
  });

  it('guards : visiteur', () => {
    expect(run(customerGuard, '/panier')).toBe('/connexion?retour=%2Fpanier');
    expect(run(adminGuard, '/admin')).toBe('/connexion?retour=%2Fadmin');
    expect(run(guestGuard, '/connexion')).toBe(true);
  });

  it('guards : client', () => {
    loginAs('CUSTOMER');
    expect(run(customerGuard, '/panier')).toBe(true);
    expect(run(adminGuard, '/admin')).toBe('/compte');
    expect(run(guestGuard, '/connexion')).toBe('/compte');
  });

  it('guards : administrateur', () => {
    loginAs('ADMIN');
    expect(run(adminGuard, '/admin')).toBe(true);
    expect(run(customerGuard, '/panier')).toBe('/admin');
  });
});
