import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { authResponse, product } from '../../../testing/fixtures';
import { click, render, setup, text, type } from '../../../testing/setup';
import { ProductCard } from '../../shared/product-card';
import { Catalog } from './catalog';
import { Login } from './login';
import { Register } from './register';

describe('Pages publiques', () => {
  let http: HttpTestingController;
  let navigate: ReturnType<typeof vi.spyOn>;

  beforeEach(() => {
    http = setup();
    navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
  });
  afterEach(() => http.verify());

  it('connexion : un formulaire vide n’est pas envoyé', async () => {
    const page = await render(Login);
    click(page, 'Se connecter');
    await page.whenStable();
    expect(text(page)).toContain('Ce champ est obligatoire.');
  });

  it('connexion : affiche l’erreur du serveur', async () => {
    const page = await render(Login);
    type(page, ['sara@test.ma', 'faux']);
    click(page, 'Se connecter');
    http
      .expectOne('/api/auth/login')
      .flush({ message: 'Email ou mot de passe incorrect.' }, { status: 401, statusText: 'Unauthorized' });
    await page.whenStable();
    expect(text(page)).toContain('Email ou mot de passe incorrect.');
  });

  it.each([
    ['CUSTOMER', '/compte'],
    ['ADMIN', '/admin'],
  ] as const)('connexion : %s arrive sur %s', async (role, destination) => {
    const page = await render(Login);
    type(page, ['sara@test.ma', 'motdepasse1']);
    click(page, 'Se connecter');
    http.expectOne('/api/auth/login').flush(authResponse(role));
    expect(navigate).toHaveBeenCalledWith(destination);
  });

  it('inscription : refuse deux mots de passe différents', async () => {
    const page = await render(Register);
    type(page, ['Sara', 'Alami', 'sara@test.ma', 'motdepasse1', 'motdepasse2']);
    click(page, 'Créer mon compte');
    await page.whenStable();
    expect(text(page)).toContain('Les deux mots de passe sont différents.');
  });

  it('inscription : place les erreurs du serveur sous les champs', async () => {
    const page = await render(Register);
    type(page, ['Sara', 'Alami', 'sara@test.ma', 'motdepasse1', 'motdepasse1']);
    click(page, 'Créer mon compte');
    http
      .expectOne('/api/auth/register')
      .flush({ message: 'Invalide', fieldErrors: { email: 'Email refusé' } }, { status: 400, statusText: 'Bad Request' });
    await page.whenStable();
    expect(text(page)).toContain('Email refusé');
  });

  it('catalogue : affiche les produits, ou une erreur avec un nouvel essai', async () => {
    const page = await render(Catalog);
    http.expectOne('/api/products').flush(null, { status: 503, statusText: 'Unavailable' });
    await page.whenStable();
    expect(text(page)).toContain('Le serveur ne répond pas');
    click(page, 'Réessayer');
    http.expectOne('/api/products').flush([product()]);
    await page.whenStable();
    expect(text(page)).toContain('Lanterne');
  });

  it('carte produit : prix en MAD et état du stock', async () => {
    expect(text(await render(ProductCard, { product: product() }))).toContain('420,00 MAD');
    expect(text(await render(ProductCard, { product: product({ stockQuantity: 2 }) }))).toContain('Plus que 2');
    expect(text(await render(ProductCard, { product: product({ stockQuantity: 0 }) }))).toContain('Épuisé');
  });
});
