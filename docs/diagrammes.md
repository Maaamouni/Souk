# Comment fonctionne l'application, fichier par fichier

Chaque diagramme suit une action de l'utilisateur, depuis l'écran jusqu'à la base de données.
Une version PDF, lisible sans outil, se trouve dans [diagrammes.pdf](diagrammes.pdf).

## 1. Vue d'ensemble

Toutes les actions traversent les mêmes couches. Chaque couche ne parle qu'à la suivante.

```mermaid
flowchart TB
    subgraph F["Navigateur : frontend/src/app"]
        P["Page<br/>features/**/*.ts"] --> SV["Service HTTP<br/>core/*.service.ts"]
        SV --> I["auth.interceptor.ts<br/>ajoute le jeton"]
    end
    subgraph B["Serveur : backend/src/main/java/com/ecommerce"]
        J["JwtAuthenticationFilter.java<br/>qui fait la demande ?"] --> SC["SecurityConfig.java<br/>a-t-il le droit ?"]
        SC --> C["Controller<br/>reçoit et valide le DTO"]
        C --> S["Service<br/>règles métier et transaction"]
        S --> R["Repository<br/>lecture et écriture"]
        R --> E["Entity<br/>une ligne de table"]
        S --> M["Mapper<br/>entité vers DTO"]
        S -. "règle non respectée" .-> G["GlobalExceptionHandler.java<br/>erreur JSON"]
    end
    I -->|"JSON sur /api"| J
    E --> D[("PostgreSQL")]
```

## 2. Quel fichier pour quelle fonction ?

| Fonction | Page Angular | Service Angular | Controller | Service Java | Repository | Entité | Table |
|---|---|---|---|---|---|---|---|
| Inscription | `register.ts` | `auth.service.ts` | `AuthController` | `AuthService` | `UserRepository` | `User` | `users` |
| Connexion | `login.ts` | `auth.service.ts` | `AuthController` | `AuthService` | `UserRepository` | `User` | `users` |
| Profil | `profile.ts` | `auth.service.ts` | `UserController` | `UserService` | `UserRepository` | `User` | `users` |
| Catalogue | `home.ts`, `catalog.ts`, `product-detail.ts` | `product.service.ts` | `ProductController` | `ProductService` | `ProductRepository` | `Product` | `products` |
| Panier | `cart.ts` | `cart.service.ts` | `CartController` | `CartService` | `CartItemRepository` | `CartItem` | `cart_items` |
| Commande et suivi | `checkout.ts`, `my-orders.ts`, `my-order-detail.ts` | `order.service.ts` | `OrderController` | `OrderService` | `OrderRepository` | `Order`, `OrderItem`, `OrderStatusHistory` | `orders`, `order_items`, `order_status_history` |
| Support client | `new-ticket.ts`, `my-tickets.ts`, `my-ticket-detail.ts` | `support.service.ts` | `SupportController` | `SupportService` | `SupportTicketRepository` | `SupportTicket`, `SupportReply` | `support_tickets`, `support_replies` |
| Admin : produits | `products.ts`, `product-form.ts` | `product.service.ts` | `AdminProductController` | `ProductService` | `ProductRepository` | `Product` | `products` |
| Admin : clients | `customers.ts`, `customer-detail.ts` | `admin.service.ts` | `AdminCustomerController` | `UserService` | `UserRepository` | `User` | `users` |
| Admin : commandes | `orders.ts`, `order-detail.ts` | `order.service.ts` | `AdminOrderController` | `OrderService` | `OrderRepository` | `Order` | `orders` |
| Admin : support | `tickets.ts`, `ticket-detail.ts` | `support.service.ts` | `AdminSupportController` | `SupportService` | `SupportTicketRepository` | `SupportTicket` | `support_tickets` |
| Admin : statistiques | `dashboard.ts` | `admin.service.ts` | `DashboardController` | `DashboardService` | tous | (lecture seule) | (lecture seule) |

## 3. Créer un compte

```mermaid
sequenceDiagram
    actor V as Visiteur
    participant P as register.ts
    participant AS as auth.service.ts
    participant C as AuthController.java
    participant S as AuthService.java
    participant R as UserRepository.java
    participant DB as Table users
    V->>P: remplit le formulaire
    P->>AS: register()
    AS->>C: POST /api/auth/register
    C->>C: vérifie les champs (RegisterRequest.java)
    C->>S: register(request)
    S->>R: existsByEmail(email)
    R->>DB: SELECT
    alt email déjà utilisé
        S-->>P: ConflictException, erreur 409
        P-->>V: « Un compte existe déjà avec cet email »
    else email libre
        S->>S: chiffre le mot de passe (BCrypt), rôle CUSTOMER imposé
        S->>R: save(User.java)
        R->>DB: INSERT
        S->>S: crée le jeton (JwtService.java)
        S-->>C: AuthResponse.java
        C-->>AS: 201, jeton et profil
        AS->>AS: garde la session dans l'onglet
        P-->>V: page « Mon compte »
    end
```

## 4. Se connecter

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant P as login.ts
    participant AS as auth.service.ts
    participant C as AuthController.java
    participant S as AuthService.java
    participant R as UserRepository.java
    U->>P: email et mot de passe
    P->>AS: login()
    AS->>C: POST /api/auth/login
    C->>S: login(request)
    S->>R: findByEmail(email)
    alt email inconnu ou mauvais mot de passe
        S-->>P: 401, même message dans les deux cas
    else compte désactivé
        S-->>P: 403
    else identifiants corrects
        S-->>AS: jeton valable 1 heure
        P->>P: homeFor() dans guards.ts
        P-->>U: /compte pour un client, /admin pour un administrateur
    end
```

## 5. Contrôle d'accès à chaque requête

```mermaid
flowchart TD
    A["Requête vers /api/..."] --> B{"Jeton valide ?<br/>JwtService.java"}
    B -->|non| P{"Route publique ?<br/>SecurityConfig.java"}
    B -->|oui| U{"Compte actif en base ?<br/>JwtAuthenticationFilter.java"}
    U -->|non| P
    P -->|oui| OK["Controller"]
    P -->|non| E401["401 : retour à la connexion<br/>auth.interceptor.ts"]
    U -->|oui| R{"Bon rôle ?<br/>SecurityConfig.java"}
    R -->|non| E403["403 : accès refusé"]
    R -->|oui| O{"La donnée appartient-elle<br/>à ce client ? (service)"}
    O -->|non| E404["404 : introuvable"]
    O -->|oui| OK
```

## 6. Ajouter un produit au panier

```mermaid
sequenceDiagram
    actor U as Client
    participant P as product-detail.ts
    participant CS as cart.service.ts
    participant C as CartController.java
    participant S as CartService.java
    participant E as Product.java
    participant R as CartItemRepository.java
    participant DB as Table cart_items
    U->>P: « Ajouter au panier »
    P->>CS: add(produit, quantité)
    CS->>C: POST /api/cart/items
    C->>S: addItem(client, request)
    S->>E: checkAvailable(quantité totale)
    alt produit inactif ou stock insuffisant
        S-->>P: 409, message affiché
    else disponible
        S->>R: save(CartItem.java)
        R->>DB: INSERT ou UPDATE
        S->>S: recalcule les totaux (CartMapper.java)
        S-->>CS: CartResponse.java
        CS-->>U: compteur du panier mis à jour
    end
```

## 7. Passer une commande

Tout se passe dans une seule transaction : si une étape échoue, rien n'est enregistré.

```mermaid
sequenceDiagram
    actor U as Client
    participant P as checkout.ts
    participant C as OrderController.java
    participant S as OrderService.java
    participant CR as CartItemRepository.java
    participant PR as ProductRepository.java
    participant OR as OrderRepository.java
    U->>P: adresse, puis « Confirmer »
    P->>C: POST /api/orders (adresse seulement)
    C->>S: createFromCart(client, adresse)
    rect rgb(233, 231, 251)
        Note over S,OR: Transaction
        S->>CR: findByUserIdForUpdate() : lit et verrouille le panier
        S->>PR: findAllForUpdate() : lit et verrouille les produits
        S->>S: Product.removeFromStock() : vérifie et retire du stock
        S->>S: Order.addItem() : copie le nom et le prix du moment
        S->>CR: deleteAll() : vide le panier
        S->>OR: save(Order.java) : orders, order_items, order_status_history
    end
    alt panier vide ou stock insuffisant
        S-->>P: 409, tout est annulé
    else succès
        S-->>P: 201, référence CMD-...
        P-->>U: order-confirmation.ts
    end
```

## 8. Faire avancer ou annuler une commande

```mermaid
sequenceDiagram
    actor A as Administrateur
    actor U as Client
    participant PA as order-detail.ts
    participant PC as my-order-detail.ts
    participant CA as AdminOrderController.java
    participant CC as OrderController.java
    participant S as OrderService.java
    participant E as Order.java
    participant DB as orders, order_status_history
    A->>PA: « Passer à Expédiée »
    PA->>CA: PATCH /api/admin/orders/{id}/status
    CA->>S: updateStatus()
    S->>E: changeStatus() : transition permise ? (OrderStatus.java)
    E->>DB: nouveau statut, date et auteur
    U->>PC: « Annuler la commande »
    PC->>CC: POST /api/orders/my/{id}/cancel
    CC->>S: cancelByCustomer() : seulement si PENDING
    S->>E: changeStatus(CANCELLED)
    S->>S: remet les articles en stock
    E->>DB: CANCELLED, date et auteur
```

Statuts possibles, définis dans `OrderStatus.java` et affichés par `order-timeline.ts` :

```mermaid
stateDiagram-v2
    direction LR
    [*] --> PENDING
    PENDING --> CONFIRMED
    CONFIRMED --> PROCESSING
    PROCESSING --> SHIPPED
    SHIPPED --> DELIVERED
    PENDING --> CANCELLED
    CONFIRMED --> CANCELLED
    PROCESSING --> CANCELLED
```

## 9. Créer un produit (administrateur)

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant P as product-form.ts
    participant PS as product.service.ts
    participant C as AdminProductController.java
    participant S as ProductService.java
    participant R as ProductRepository.java
    participant DB as Table products
    A->>P: remplit la fiche
    P->>PS: create()
    PS->>C: POST /api/admin/products
    C->>C: vérifie les champs (ProductRequest.java)
    C->>S: create(request)
    S->>R: lockProductCreation() : une création à la fois
    S->>R: count()
    alt déjà 6 produits
        S-->>P: 409, limite atteinte
    else moins de 6
        S->>R: save(Product.java)
        R->>DB: INSERT
        S-->>P: 201, retour à la liste
    end
```

## 10. Demande au support

```mermaid
sequenceDiagram
    actor U as Client
    actor A as Administrateur
    participant PC as new-ticket.ts, my-ticket-detail.ts
    participant PA as ticket-detail.ts
    participant CC as SupportController.java
    participant CA as AdminSupportController.java
    participant S as SupportService.java
    participant E as SupportTicket.java
    U->>PC: écrit une demande
    PC->>CC: POST /api/support/tickets
    CC->>S: create()
    S->>E: enregistrée dans support_tickets, statut OPEN
    A->>PA: répond
    PA->>CA: POST /api/admin/support/tickets/{id}/replies
    CA->>S: replyAsAdmin()
    S->>E: addReply() : support_replies, statut WAITING_FOR_CUSTOMER
    U->>PC: répond à son tour
    PC->>CC: POST /api/support/tickets/my/{id}/replies
    CC->>S: replyAsCustomer()
    S->>E: addReply() : statut IN_PROGRESS
```

## 11. Démarrage de l'application

```mermaid
flowchart LR
    DC["docker-compose.yml<br/>lit .env"] --> DB[("PostgreSQL")]
    DB --> F["Flyway<br/>V1__create_schema.sql<br/>crée les tables"]
    F --> AD["AdminInitializer.java<br/>crée le premier admin"]
    F --> DD["DemoDataInitializer.java<br/>six produits d'exemple<br/>si DEMO_DATA=true"]
    AD --> N["nginx.conf<br/>sert Angular et relaie /api"]
    DD --> N
```

Le schéma des tables se trouve dans [00-conception.md](00-conception.md#3-schéma-de-base-de-données).
