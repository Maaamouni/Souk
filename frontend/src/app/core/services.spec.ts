import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { cart } from '../../testing/fixtures';
import { setup } from '../../testing/setup';
import { CartService } from './cart.service';
import { OrderService } from './order.service';
import { ProductService } from './product.service';

describe('Services HTTP', () => {
  let http: HttpTestingController;

  beforeEach(() => (http = setup()));
  afterEach(() => http.verify());

  it('le panier garde les totaux envoyés par le serveur', () => {
    const service = TestBed.inject(CartService);
    service.add(1, 2).subscribe();
    const call = http.expectOne('/api/cart/items');
    expect(call.request.body).toEqual({ productId: 1, quantity: 2 });
    call.flush(cart(2));
    expect(service.count()).toBe(2);
    expect(service.cart()?.totalAmount).toBe(840);
  });

  it('la recherche de commandes n’envoie pas les filtres vides', () => {
    TestBed.inject(OrderService).search({ reference: '', status: 'SHIPPED', page: 0 }).subscribe();
    const call = http.expectOne((request) => request.url === '/api/admin/orders');
    expect(call.request.params.toString()).toBe('status=SHIPPED&page=0');
  });

  it('le stock se modifie avec PATCH', () => {
    TestBed.inject(ProductService).setStock(3, 12).subscribe();
    const call = http.expectOne('/api/admin/products/3/stock');
    expect(call.request.method).toBe('PATCH');
    expect(call.request.body).toEqual({ stockQuantity: 12 });
  });
});
