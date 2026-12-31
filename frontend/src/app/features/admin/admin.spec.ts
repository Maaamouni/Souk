import { HttpTestingController } from '@angular/common/http/testing';
import { order, product } from '../../../testing/fixtures';
import { click, render, setup, text } from '../../../testing/setup';
import { DashboardSummary } from '../../core/models';
import { Dashboard } from './dashboard';
import { AdminOrderDetail } from './order-detail';
import { AdminProducts } from './products';

const SUMMARY: DashboardSummary = {
  totalProducts: 6,
  totalCustomers: 12,
  totalOrders: 4,
  totalRevenue: 840,
  openTickets: 2,
  ordersByStatus: { PENDING: 1, CONFIRMED: 0, PROCESSING: 0, SHIPPED: 0, DELIVERED: 2, CANCELLED: 1 },
  ordersPerDay: [
    { day: '2026-12-26', count: 1 },
    { day: '2026-12-27', count: 4 },
  ],
  lowStockProducts: [product({ stockQuantity: 2 })],
};

describe('Administration', () => {
  let http: HttpTestingController;

  beforeEach(() => (http = setup()));
  afterEach(() => http.verify());

  it('tableau de bord : chiffres, graphiques et stock faible', async () => {
    const page = await render(Dashboard);
    http.expectOne('/api/admin/dashboard/summary').flush(SUMMARY);
    await page.whenStable();
    expect(text(page)).toContain('840,00 MAD');
    expect(text(page)).toContain('2 en stock');
    const bars = [...(page.nativeElement as HTMLElement).querySelectorAll<HTMLElement>('.day-chart .bar')];
    expect(bars.map((bar) => bar.style.height)).toEqual(['25%', '100%']);
  });

  it('produits : le bouton d’ajout disparaît à six produits', async () => {
    const page = await render(AdminProducts);
    http.expectOne('/api/admin/products').flush([1, 2, 3, 4, 5, 6].map((id) => product({ id })));
    await page.whenStable();
    expect(text(page)).toContain('Limite atteinte');
    expect(text(page)).not.toContain('Ajouter un produit');
  });

  it('commande : propose seulement les statuts permis et enregistre le choix', async () => {
    const page = await render(AdminOrderDetail, { id: '7' });
    http.expectOne('/api/admin/orders/7').flush(order());
    await page.whenStable();
    expect(text(page)).not.toContain('Passer à « Livrée »');

    click(page, 'Passer à « Confirmée »');
    const call = http.expectOne('/api/admin/orders/7/status');
    expect(call.request.body).toEqual({ status: 'CONFIRMED' });
    call.flush(order({ status: 'CONFIRMED', nextStatuses: ['PROCESSING', 'CANCELLED'] }));
    await page.whenStable();
    expect(text(page)).toContain('Passer à « En préparation »');
  });
});
