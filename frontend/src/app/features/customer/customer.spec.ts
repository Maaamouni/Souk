import { HttpTestingController } from '@angular/common/http/testing';
import { cart, order } from '../../../testing/fixtures';
import { click, render, setup, text } from '../../../testing/setup';
import { OrderTimeline } from '../../shared/order-timeline';
import { CartPage } from './cart';
import { MyOrderDetail } from './my-order-detail';
import { MyTicketDetail } from './my-ticket-detail';

describe('Espace client', () => {
  let http: HttpTestingController;

  beforeEach(() => (http = setup()));
  afterEach(() => http.verify());

  it('panier : augmenter la quantité affiche le total recalculé par le serveur', async () => {
    const page = await render(CartPage);
    http.expectOne('/api/cart').flush(cart(2));
    await page.whenStable();
    expect(text(page)).toContain('840,00 MAD');

    click(page, 'Augmenter la quantité');
    const call = http.expectOne('/api/cart/items/5');
    expect(call.request.body).toEqual({ quantity: 3 });
    call.flush(cart(3));
    await page.whenStable();
    expect(text(page)).toContain('260,00 MAD');
  });

  it('panier : bloque la commande si un article manque de stock', async () => {
    const page = await render(CartPage);
    http.expectOne('/api/cart').flush(cart(2, false));
    await page.whenStable();
    expect(text(page)).toContain('Il n’en reste que 1.');
    expect(text(page)).not.toContain('Passer la commande');
  });

  it('suivi : montre les étapes franchies et celles à venir', async () => {
    const page = await render(OrderTimeline, { history: order().history });
    const element = page.nativeElement as HTMLElement;
    expect(element.querySelectorAll('li')).toHaveLength(5);
    expect(element.querySelectorAll('.is-done')).toHaveLength(1);
    expect(element.querySelector('[aria-current=step]')?.textContent).toContain('En attente');
  });

  it('suivi : une commande annulée n’affiche plus d’étape à venir', async () => {
    const cancelled = {
      previousStatus: 'PENDING',
      newStatus: 'CANCELLED',
      changedByRole: 'CUSTOMER',
      changedAt: '2026-12-27T11:00:00',
    };
    const page = await render(OrderTimeline, { history: [...order().history, cancelled] });
    expect(text(page)).toContain('Annulée');
    expect(text(page)).not.toContain('À venir');
  });

  it.each([
    ['PENDING', true],
    ['CONFIRMED', false],
  ] as const)('commande %s : annulation possible = %s', async (status, cancellable) => {
    const page = await render(MyOrderDetail, { id: '7' });
    http.expectOne('/api/orders/my/7').flush(order({ status }));
    await page.whenStable();
    expect(text(page).includes('Annuler la commande')).toBe(cancellable);
  });

  it('support : après l’envoi, le champ de réponse est vide et sans erreur', async () => {
    const ticket = { id: 3, subject: 'Aide', category: 'OTHER', status: 'OPEN', message: 'Bonjour', replies: [] };
    const page = await render(MyTicketDetail, { id: '3' });
    http.expectOne('/api/support/tickets/my/3').flush(ticket);
    await page.whenStable();
    const field = (page.nativeElement as HTMLElement).querySelector('textarea')!;
    field.value = 'Merci';
    field.dispatchEvent(new Event('input'));
    click(page, 'Envoyer la réponse');
    http.expectOne('/api/support/tickets/my/3/replies').flush(ticket);
    await page.whenStable();
    expect(field.value).toBe('');
    expect(text(page)).not.toContain('Ce champ est obligatoire.');
  });
});
