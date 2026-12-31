import { AuthResponse, Cart, Order, Product, Role } from '../app/core/models';

export const product = (overrides: Partial<Product> = {}): Product => ({
  id: 1,
  name: 'Lanterne',
  description: 'En métal',
  price: 420,
  imageUrl: null,
  stockQuantity: 10,
  active: true,
  createdAt: '2026-12-01T10:00:00',
  updatedAt: '2026-12-01T10:00:00',
  ...overrides,
});

export const authResponse = (role: Role, expiresInSeconds = 3600): AuthResponse => ({
  token: 'jeton',
  expiresInSeconds,
  user: {
    id: 1,
    firstName: 'Sara',
    lastName: 'Alami',
    email: 'sara@test.ma',
    role,
    active: true,
    createdAt: '2026-12-01T10:00:00',
  },
});

export const cart = (quantity = 2, available = true): Cart => ({
  items: [
    {
      id: 5,
      productId: 1,
      productName: 'Lanterne',
      imageUrl: null,
      unitPrice: 420,
      quantity,
      subtotal: 420 * quantity,
      availableStock: available ? 10 : 1,
      available,
    },
  ],
  totalQuantity: quantity,
  totalAmount: 420 * quantity,
});

export const order = (overrides: Partial<Order> = {}): Order => ({
  id: 7,
  reference: 'CMD-20261227-ABCDEF',
  status: 'PENDING',
  nextStatuses: ['CONFIRMED', 'CANCELLED'],
  totalAmount: 840,
  createdAt: '2026-12-27T10:00:00',
  customerId: 1,
  customerName: 'Sara Alami',
  customerEmail: 'sara@test.ma',
  shippingAddress: '12 rue des Orangers',
  shippingCity: 'Rabat',
  shippingPostalCode: '10000',
  shippingCountry: 'Maroc',
  items: [{ id: 1, productId: 1, productName: 'Lanterne', unitPrice: 420, quantity: 2, subtotal: 840 }],
  history: [
    { previousStatus: null, newStatus: 'PENDING', changedByRole: 'CUSTOMER', changedAt: '2026-12-27T10:00:00' },
  ],
  ...overrides,
});
