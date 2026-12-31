# Souk Six

Mini boutique en ligne, limitée à six produits, avec espace client et administration.
Java 21, Spring Boot, Angular et PostgreSQL.

## Lancer avec Docker

```bash
docker compose up -d --build
```

Le site est sur <http://localhost:8088>. L'administrateur se connecte sur la même page de connexion, avec `ADMIN_EMAIL` et `ADMIN_PASSWORD`.

Ne remplacez pas un `.env` qui fonctionne déjà. PostgreSQL et le compte administrateur gardent les mots de passe de leur création : changer `DB_PASSWORD` ensuite donne `password authentication failed` et un backend « unhealthy ». Remettez l'ancienne valeur, ou repartez d'une base vide avec `docker compose down -v` (efface toutes les données).

`docker compose down` arrête tout en gardant les données. L'option `-v` les efface.

## Lancer pour développer

```bash
docker compose up -d db
cd backend && mvn spring-boot:run       # http://localhost:8080
cd frontend && npm ci && npm start      # http://localhost:4200, dans un autre terminal
```

Le backend lit tout seul le fichier `.env` à la racine. Depuis un IDE, lancer `EcommerceApplication`.

La documentation de l'API est sur <http://localhost:8080/swagger-ui.html>. Pour Postman, importer `http://localhost:8080/v3/api-docs`.

## Tests

| Commande | Contenu |
|---|---|
| `cd backend && mvn test` | Tests unitaires (JUnit, Mockito) |
| `cd backend && mvn verify` | Les mêmes, puis les tests d'intégration sur un vrai PostgreSQL (Docker requis) |
| `cd frontend && npx ng test --watch=false` | Tests Angular |

GitHub Actions les relance à chaque push, sur toutes les branches (`.github/workflows/ci.yml`). Sur `main`, il vérifie aussi que les images Docker se construisent.

## Comprendre le code

- [docs/diagrammes.md](docs/diagrammes.md) : chaque fonction, de l'écran à la base, avec les fichiers concernés
- [docs/00-conception.md](docs/00-conception.md) : décisions, schéma de base, contrats d'API

```text
backend/src/main/java/com/ecommerce/<module>/
    controller/  service/  repository/  entity/  dto/  mapper/
backend/src/test/java/com/ecommerce/
    <module>/       tests unitaires (*Test)
    integration/    tests d'intégration (*IT)
frontend/src/app/
    core/           services HTTP, session, guards
    shared/         composants réutilisés
    layout/         cadre de la boutique et de l'administration
    features/       pages : public, customer, admin
frontend/src/styles/
    tokens.css      couleurs, polices, espacements
```

## Administrateur

Il est créé au démarrage s'il n'en existe aucun. Changer `ADMIN_PASSWORD` ensuite ne modifie pas le compte existant.

## Avant la mise en production

- Mettre un serveur HTTPS devant le port 8088 et adapter `CORS_ALLOWED_ORIGINS`.
- Limiter les tentatives de connexion au niveau de ce serveur : l'application ne le fait pas.
- Prévoir une sauvegarde de la base.
- Remplacer l'email de contact dans `frontend/src/app/core/shop.config.ts` et mettre `DEMO_DATA=false`.
- Il n'y a ni envoi d'emails ni récupération de mot de passe oublié.
