# Conception : mini plateforme e-commerce

Étape « Before Development » du `Claude.md` (section 14). Statut : **validée**.

## 1. Versions retenues

| Élément | Version |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.1 |
| Angular / Angular Material | 22.3 |
| PostgreSQL | 17 (Docker, port **5433**, car 5432 est déjà pris sur la machine) |
| Migrations | Flyway |
| Tests d'intégration | Testcontainers 2 (vrai PostgreSQL, pas H2) |

## 2. Points manquants ou ambigus

### Décidés avec le porteur du projet

| # | Question | Décision |
|---|---|---|
| Q1 | Paiement | À la livraison, sans prestataire |
| Q2 | Devise | MAD |
| Q3 | Le client peut-il annuler sa commande ? | Oui, tant qu'elle est `PENDING` |

### Autres choix de conception

| Sujet | Constat | Décision |
|---|---|---|
| Limite de 6 produits | Actifs seulement, ou tous ? | Tous, inactifs compris (« must never contain more than six ») |
| Suppression d'un produit déjà commandé | L'interdire bloquerait une des 6 places pour toujours | Permise si aucune commande en cours ne le contient. `order_items.product_id` passe à `NULL` et les snapshots conservent l'historique |
| Panier | Aucune entité prévue en section 7 | Ajout de `cart_items`, panier stocké en base |
| Réponse du client à un ticket | `WAITING_FOR_CUSTOMER` existe, mais aucun endpoint client | Ajout de `POST /api/support/tickets/my/{id}/replies` |
| Profil | Page prévue, mais aucun endpoint | Ajout de `PUT /api/users/me` (nom et prénom seulement, jamais le rôle) |
| Stock | Que faire en cas d'annulation ? | Le stock est remis en vente |
| Commandes simultanées | Risque de vendre plus que le stock | Verrou `PESSIMISTIC_WRITE` sur les produits, pris par id croissant pour éviter les interblocages |
| Chiffre d'affaires | Non défini | Somme des commandes `DELIVERED` |
| Stock faible | Seuil non défini | 5 unités ou moins, configurable |
| Images | « Upload or configure » | URL d'image pour le MVP, pas d'upload |
| Frais de livraison | Non mentionnés | Aucun |
| Jeton | Durée et stockage non définis | JWT de 1 h, en `sessionStorage`, sans refresh token. Le compte est relu à chaque requête : une désactivation prend effet immédiatement |
| Premier administrateur | « Secure initialization » | Créé au démarrage depuis `ADMIN_EMAIL` et `ADMIN_PASSWORD`, s'il n'existe aucun admin. Aucun mot de passe par défaut |

### Transitions de statut d'une commande

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> CONFIRMED
    CONFIRMED --> PROCESSING
    PROCESSING --> SHIPPED
    SHIPPED --> DELIVERED
    PENDING --> CANCELLED
    CONFIRMED --> CANCELLED
    PROCESSING --> CANCELLED
    DELIVERED --> [*]
    CANCELLED --> [*]
```

## 3. Schéma de base de données

```mermaid
erDiagram
    users ||--o{ cart_items : possede
    users ||--o{ orders : passe
    users ||--o{ support_tickets : ouvre
    users ||--o{ support_replies : ecrit
    users ||--o{ order_status_history : modifie
    products ||--o{ cart_items : dans
    products |o--o{ order_items : reference
    orders ||--|{ order_items : contient
    orders ||--|{ order_status_history : trace
    orders |o--o{ support_tickets : concerne
    support_tickets ||--o{ support_replies : recoit

    users {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar password_hash
        varchar role
        boolean active
        timestamp created_at
    }
    products {
        bigint id PK
        varchar name
        text description
        numeric price
        varchar image_url
        int stock_quantity
        boolean active
        timestamp created_at
        timestamp updated_at
    }
    cart_items {
        bigint id PK
        bigint user_id FK
        bigint product_id FK
        int quantity
    }
    orders {
        bigint id PK
        varchar reference UK
        bigint customer_id FK
        varchar status
        numeric total_amount
        varchar shipping_address
        varchar shipping_city
        varchar shipping_postal_code
        varchar shipping_country
        timestamp created_at
    }
    order_items {
        bigint id PK
        bigint order_id FK
        bigint product_id FK "nullable"
        varchar product_name_snapshot
        numeric unit_price_snapshot
        int quantity
        numeric subtotal
    }
    order_status_history {
        bigint id PK
        bigint order_id FK
        varchar previous_status "nullable"
        varchar new_status
        bigint changed_by FK
        timestamp changed_at
    }
    support_tickets {
        bigint id PK
        bigint customer_id FK
        bigint order_id FK "nullable"
        varchar subject
        varchar category
        text message
        varchar status
        timestamp created_at
    }
    support_replies {
        bigint id PK
        bigint ticket_id FK
        bigint author_id FK
        text message
        timestamp created_at
    }
```

Contraintes : `price > 0`, `stock_quantity >= 0`, `quantity > 0`, unicité de `(user_id, product_id)` dans `cart_items`, index sur chaque clé étrangère et sur `orders.status` et `support_tickets.status`.

## 4. Architecture backend

Un package par module métier et, dans chacun, les mêmes couches :

```mermaid
flowchart LR
    A[Requête HTTP] --> F[JwtAuthenticationFilter]
    F --> C[Controller<br/>HTTP et validation du DTO]
    C --> S[Service<br/>règles métier, transaction]
    S --> R[Repository<br/>Spring Data JPA]
    R --> E[Entity]
    E --> D[(PostgreSQL)]
    S -. exception .-> G[GlobalExceptionHandler]
```

```text
backend/src/main/java/com/ecommerce/
├── config/      SecurityConfig, OpenApiConfig, AdminInitializer
├── security/    JwtService, JwtAuthenticationFilter
├── common/      exception/, response/
├── auth/        controller, service, dto
├── user/        controller, service, repository, entity, dto, mapper
├── product/     idem
├── cart/        idem
├── order/       idem
├── support/     idem
└── dashboard/   controller, service, dto
```

Un controller n'appelle jamais un repository, et une entité ne sort jamais d'un service vers l'API.

Exemple, création d'un utilisateur :

```mermaid
sequenceDiagram
    actor U as Visiteur
    participant P as register.ts
    participant AS as auth.service.ts
    participant C as AuthController.java
    participant S as AuthService.java
    participant R as UserRepository.java
    participant DB as PostgreSQL (users)
    U->>P: remplit le formulaire
    P->>AS: register(données)
    AS->>C: POST /api/auth/register
    C->>C: valide RegisterRequest.java
    C->>S: register(request)
    S->>R: existsByEmail(email)
    alt email déjà utilisé
        S-->>P: 409 via GlobalExceptionHandler.java
    else email libre
        S->>S: hash BCrypt, rôle CUSTOMER forcé
        S->>R: save(User.java)
        R->>DB: INSERT INTO users
        S-->>C: AuthResponse (JWT et profil)
        C-->>P: 201 Created
    end
```

Chaque parcours aura ce type de diagramme dans `docs/`, vérifié contre les vrais noms de fichiers une fois le code écrit.

## 5. Architecture frontend

```text
frontend/src/app/
├── core/       services HTTP, guards, intercepteur JWT, modèles
├── shared/     carte produit, badge de statut, timeline, états vide/erreur/chargement
├── layout/     en-tête, pied de page, menu admin
└── features/
    ├── public/    accueil, catalogue, détail produit, connexion, inscription
    ├── customer/  espace client, profil, panier, checkout, confirmation, commandes, support
    └── admin/     tableau de bord, produits, clients, commandes, support
```

Composants standalone, chargement différé par zone, formulaires réactifs. Interface en français. Style : fond clair, une seule couleur d'accent, grandes images produit, variables CSS centralisées dans un seul fichier.

## 6. Contrats d'API

Les endpoints de la section 9 du `Claude.md` sont repris tels quels. Ajouts :

| Méthode | Chemin | Accès |
|---|---|---|
| `PUT` | `/api/users/me` | Connecté |
| `POST` | `/api/orders/my/{id}/cancel` | Client propriétaire |
| `POST` | `/api/support/tickets/my/{id}/replies` | Client propriétaire |
| `GET` | `/api/admin/products` | Admin (inclut les inactifs) |

Listes admin paginées : `{ content, page, size, totalElements, totalPages }`.
Erreurs : `{ timestamp, status, code, message, path, fieldErrors }`.

| Code | Cas |
|---|---|
| 400 | Champ invalide |
| 401 | Jeton absent ou expiré, mauvais identifiants |
| 403 | Rôle insuffisant |
| 404 | Ressource absente **ou appartenant à un autre client** |
| 409 | Email pris, 7e produit, stock insuffisant, transition interdite |

## 7. Tests

| Type | Outils | Cible |
|---|---|---|
| Unitaires backend | JUnit 5, Mockito | Chaque service, sans Spring ni base |
| Intégration backend | Spring Boot Test, MockMvc, Testcontainers | Inscription, achat complet, droits d'accès, administration, commandes simultanées |
| Frontend | Runner par défaut d'Angular CLI | Guards, intercepteur, services, formulaires, panier, suivi |
| Bout en bout | Application lancée avec Docker Compose | Parcours client et admin dans un navigateur |

## 8. Feuille de route

| Phase | Contenu | Validée quand |
|---|---|---|
| 1 | Squelettes, PostgreSQL, Flyway | Les deux applications démarrent |
| 2 | Authentification | Inscription, connexion et rôles testés |
| 3 | Produits | Limite de 6 testée |
| 4 | Panier et commande | Achat complet testé, stock juste en concurrence |
| 5 | Suivi | Transitions et historique testés |
| 6 | Support | Échange client/admin testé |
| 7 | Administration | Statistiques conformes à la base |
| 8 | Docker Compose, CI, README, diagrammes | Tout démarre avec une seule commande |
