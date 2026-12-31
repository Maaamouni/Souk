import { Routes } from '@angular/router';

export const customerRoutes: Routes = [
  { path: 'panier', title: 'Panier', loadComponent: () => import('./cart').then((m) => m.CartPage) },
  { path: 'commande', title: 'Commander', loadComponent: () => import('./checkout').then((m) => m.Checkout) },
  {
    path: 'commande/:id/confirmation',
    title: 'Commande enregistrée',
    loadComponent: () => import('./order-confirmation').then((m) => m.OrderConfirmation),
  },
  { path: 'compte', title: 'Mon compte', loadComponent: () => import('./account').then((m) => m.Account) },
  { path: 'compte/profil', title: 'Mon profil', loadComponent: () => import('./profile').then((m) => m.Profile) },
  {
    path: 'compte/commandes',
    title: 'Mes commandes',
    loadComponent: () => import('./my-orders').then((m) => m.MyOrders),
  },
  {
    path: 'compte/commandes/:id',
    title: 'Ma commande',
    loadComponent: () => import('./my-order-detail').then((m) => m.MyOrderDetail),
  },
  {
    path: 'compte/support',
    title: 'Mes demandes',
    loadComponent: () => import('./my-tickets').then((m) => m.MyTickets),
  },
  {
    path: 'compte/support/nouveau',
    title: 'Nouvelle demande',
    loadComponent: () => import('./new-ticket').then((m) => m.NewTicket),
  },
  {
    path: 'compte/support/:id',
    title: 'Ma demande',
    loadComponent: () => import('./my-ticket-detail').then((m) => m.MyTicketDetail),
  },
];
