/** Types échangés avec l'API. Chaque type correspond à un DTO Java du même nom ou presque. */

export type Role = 'CUSTOMER' | 'ADMIN';
export type OrderStatus = 'PENDING' | 'CONFIRMED' | 'PROCESSING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
export type TicketStatus = 'OPEN' | 'IN_PROGRESS' | 'WAITING_FOR_CUSTOMER' | 'RESOLVED' | 'CLOSED';
export type TicketCategory = 'ORDER' | 'DELIVERY' | 'PRODUCT' | 'ACCOUNT' | 'OTHER';

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiError {
  status: number;
  code: string;
  message: string;
  fieldErrors: Record<string, string>;
}

export interface User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  role: Role;
  active: boolean;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  expiresInSeconds: number;
  user: User;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  passwordConfirmation: string;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  imageUrl: string | null;
  stockQuantity: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export type ProductRequest = Pick<
  Product,
  'name' | 'description' | 'price' | 'imageUrl' | 'stockQuantity' | 'active'
>;

export interface CartItem {
  id: number;
  productId: number;
  productName: string;
  imageUrl: string | null;
  unitPrice: number;
  quantity: number;
  subtotal: number;
  availableStock: number;
  available: boolean;
}

export interface Cart {
  items: CartItem[];
  totalQuantity: number;
  totalAmount: number;
}

export interface ShippingAddress {
  shippingAddress: string;
  shippingCity: string;
  shippingPostalCode: string;
  shippingCountry: string;
}

export interface OrderItem {
  id: number;
  productId: number | null;
  productName: string;
  unitPrice: number;
  quantity: number;
  subtotal: number;
}

export interface OrderSummary {
  id: number;
  reference: string;
  status: OrderStatus;
  totalAmount: number;
  createdAt: string;
  customerName: string;
  items: OrderItem[];
}

export interface OrderHistoryEntry {
  previousStatus: OrderStatus | null;
  newStatus: OrderStatus;
  changedByRole: Role;
  changedAt: string;
}

export interface Order extends ShippingAddress {
  id: number;
  reference: string;
  status: OrderStatus;
  nextStatuses: OrderStatus[];
  totalAmount: number;
  createdAt: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  items: OrderItem[];
  history: OrderHistoryEntry[];
}

export interface TicketSummary {
  id: number;
  subject: string;
  category: TicketCategory;
  status: TicketStatus;
  createdAt: string;
  customerName: string;
}

export interface TicketReply {
  authorName: string;
  fromSupport: boolean;
  message: string;
  createdAt: string;
}

export interface Ticket extends TicketSummary {
  message: string;
  customerId: number;
  customerEmail: string;
  orderId: number | null;
  orderReference: string | null;
  replies: TicketReply[];
}

export interface CreateTicketRequest {
  subject: string;
  category: TicketCategory;
  message: string;
  orderId: number | null;
}

export interface DashboardSummary {
  totalProducts: number;
  totalCustomers: number;
  totalOrders: number;
  totalRevenue: number;
  openTickets: number;
  ordersByStatus: Record<OrderStatus, number>;
  ordersPerDay: { day: string; count: number }[];
  lowStockProducts: Product[];
}
