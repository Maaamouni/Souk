import { Routes } from '@angular/router';
import { adminGuard, customerGuard, guestGuard } from './core/guards';
import { ShopLayout } from './layout/shop-layout';

export const routes: Routes = [
  {
    path: 'admin',
    canActivate: [adminGuard],
    loadChildren: () => import('./features/admin/admin.routes').then((m) => m.adminRoutes),
  },
  {
    path: '',
    component: ShopLayout,
    children: [
      { path: '', title: 'Souk Six', loadComponent: () => import('./features/public/home').then((m) => m.Home) },
      {
        path: 'produits',
        title: 'Nos produits',
        loadComponent: () => import('./features/public/catalog').then((m) => m.Catalog),
      },
      {
        path: 'produits/:id',
        title: 'Produit',
        loadComponent: () => import('./features/public/product-detail').then((m) => m.ProductDetail),
      },
      {
        path: 'connexion',
        title: 'Connexion',
        canActivate: [guestGuard],
        loadComponent: () => import('./features/public/login').then((m) => m.Login),
      },
      {
        path: 'inscription',
        title: 'Créer un compte',
        canActivate: [guestGuard],
        loadComponent: () => import('./features/public/register').then((m) => m.Register),
      },
      {
        path: '',
        canActivateChild: [customerGuard],
        loadChildren: () => import('./features/customer/customer.routes').then((m) => m.customerRoutes),
      },
      {
        path: '**',
        title: 'Page introuvable',
        loadComponent: () => import('./features/public/not-found').then((m) => m.NotFound),
      },
    ],
  },
];
