import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';

/** Menu latéral de l'administration (en haut sur mobile). */
@Component({
  selector: 'app-admin-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="admin">
      <aside class="admin-menu">
        <a class="logo" routerLink="/admin"><img src="favicon.svg" alt="" />Administration</a>
        <nav aria-label="Administration">
          <a routerLink="/admin" routerLinkActive="is-active" [routerLinkActiveOptions]="{ exact: true }">
            Tableau de bord
          </a>
          <a routerLink="/admin/commandes" routerLinkActive="is-active">Commandes</a>
          <a routerLink="/admin/produits" routerLinkActive="is-active">Produits</a>
          <a routerLink="/admin/clients" routerLinkActive="is-active">Clients</a>
          <a routerLink="/admin/support" routerLinkActive="is-active">Support</a>
        </nav>
        <div class="admin-menu-end">
          <a routerLink="/">Voir la boutique</a>
          <button type="button" (click)="logout()">Déconnexion</button>
        </div>
      </aside>
      <main><router-outlet /></main>
    </div>
  `,
})
export class AdminLayout {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/connexion');
  }
}
