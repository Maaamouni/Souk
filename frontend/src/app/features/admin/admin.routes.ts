import { Routes } from '@angular/router';
import { AdminLayout } from '../../layout/admin-layout';

export const adminRoutes: Routes = [
  {
    path: '',
    component: AdminLayout,
    children: [
      { path: '', title: 'Tableau de bord', loadComponent: () => import('./dashboard').then((m) => m.Dashboard) },
      { path: 'produits', title: 'Produits', loadComponent: () => import('./products').then((m) => m.AdminProducts) },
      {
        path: 'produits/nouveau',
        title: 'Nouveau produit',
        loadComponent: () => import('./product-form').then((m) => m.ProductForm),
      },
      {
        path: 'produits/:id',
        title: 'Modifier le produit',
        loadComponent: () => import('./product-form').then((m) => m.ProductForm),
      },
      { path: 'clients', title: 'Clients', loadComponent: () => import('./customers').then((m) => m.Customers) },
      {
        path: 'clients/:id',
        title: 'Client',
        loadComponent: () => import('./customer-detail').then((m) => m.CustomerDetail),
      },
      { path: 'commandes', title: 'Commandes', loadComponent: () => import('./orders').then((m) => m.AdminOrders) },
      {
        path: 'commandes/:id',
        title: 'Commande',
        loadComponent: () => import('./order-detail').then((m) => m.AdminOrderDetail),
      },
      { path: 'support', title: 'Support', loadComponent: () => import('./tickets').then((m) => m.AdminTickets) },
      {
        path: 'support/:id',
        title: 'Demande',
        loadComponent: () => import('./ticket-detail').then((m) => m.AdminTicketDetail),
      },
      { path: '**', redirectTo: '' },
    ],
  },
];
