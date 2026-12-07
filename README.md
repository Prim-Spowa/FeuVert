<p align="center">
  <img src="assets/logo.svg" alt="Logo FeuVert" width="96" height="96">
</p>

# FeuVert

Recette client et procès-verbal de livraison. Le prestataire (freelance) liste les points à valider après une livraison ; le client les teste un par un depuis un simple lien, **accepte ou refuse chaque point avec un commentaire et une capture d'écran**. Quand tout est accepté, FeuVert génère un **procès-verbal de recette daté, en PDF**.

> Statut : MVP (v0.1.0). Mono-prestataire. Le client n'a pas de compte : il accède à sa recette par un lien secret.

## Pourquoi

Faire valider une livraison par un client non technique passe souvent par des e-mails dispersés : on ne sait plus qui a validé quoi, ni quand. En cas de litige sur un paiement ou une réclamation, il manque une preuve claire que le client a bien réceptionné le travail. FeuVert remplace ces échanges par une checklist partagée et un document final daté.

## Ce que fait FeuVert

### Côté prestataire
1. **Créer une recette** : nom du projet, nom du client, liste des points à valider (un par ligne).
2. **Envoyer le lien** : chaque recette a un lien secret (`/recette/<jeton>`, jeton aléatoire de 192 bits) à transmettre au client.
3. **Suivre l'avancement** : points acceptés, refusés ou en attente, commentaires et captures du client.
4. **Corriger et relancer** : un point refusé, une fois corrigé, est remis à valider.
5. **Ajouter des points** tant que la recette est en cours.
6. **Télécharger le procès-verbal** une fois la recette terminée.

### Côté client (sans compte)
1. Ouvrir le lien reçu : la liste des points et une barre d'avancement s'affichent.
2. Pour chaque point : **Accepter**, ou **Refuser** en expliquant pourquoi (commentaire obligatoire) et en joignant éventuellement une capture (PNG ou JPEG, 2 Mo maximum).
3. Quand le dernier point est accepté, la recette est **close** automatiquement et le procès-verbal est téléchargeable.

### Le procès-verbal
PDF en français : numéro (`PV-AAAAMMJJ-000012`), projet, client, date de la recette, tableau des points avec décision, date et commentaire, et une **empreinte SHA-256** du contenu. Cette empreinte permet de vérifier plus tard que les décisions enregistrées n'ont pas été modifiées depuis l'émission.

### Règles
- Le PV n'existe que si **tous** les points sont acceptés (et qu'il y en a au moins un).
- Un refus sans commentaire est refusé par le serveur.
- Une fois la recette close, plus aucune décision ni ajout de point n'est possible.
- Chaque décision du client est conservée dans un **journal** (table `decision`), même si le point est revu ensuite.
- Les captures sont vérifiées d'après leurs premiers octets (un fichier qui se prétend image mais n'en est pas une est rejeté).

## Architecture

```
frontend/  Angular 22          espace prestataire (/) et page client (/recette/:token)
backend/   Spring Boot 3.5     API REST /api, OpenPDF, Flyway
           └─ domain/          règles pures sans Spring (décision, capture, contenu du PV)
db         PostgreSQL 16
```

## Prérequis

- Java 21, Maven 3.9+
- Node.js 22+
- Docker (PostgreSQL en local)

## Installation et lancement

```bash
# 1. Base de données
docker compose up -d

# 2. Serveur (http://localhost:8080)
cd backend
mvn spring-boot:run

# 3. Interface (http://localhost:4200, relaie /api vers le serveur)
cd ../frontend
npm install
npm start
```

Ouvrir http://localhost:4200, créer une recette, copier le lien client et l'ouvrir dans un autre onglet.

### Configuration (variables d'environnement)

| Variable | Défaut | Rôle |
|----------|--------|------|
| `DB_URL` | `jdbc:postgresql://localhost:5434/feuvert` | Base de données |
| `DB_USER` / `DB_PASSWORD` | `feuvert` / `feuvert` | Identifiants |
| `ADMIN_TOKEN` | *(vide)* | Si défini, les routes du prestataire (`/api/projets`) exigent l'en-tête `X-Admin-Token`. **À définir dès que l'application est accessible depuis Internet.** L'interface propose un champ pour le saisir. |
| `CORS_ORIGIN` | `http://localhost:4200` | Origine autorisée pour l'interface |

## API

Prestataire (protégé par `X-Admin-Token` si `ADMIN_TOKEN` est défini) :

| Méthode | Route | Rôle |
|---------|-------|------|
| `GET` | `/api/projets` | Lister les recettes |
| `POST` | `/api/projets` | Créer `{ nom, clientNom, description, points[] }` |
| `GET` | `/api/projets/{id}` | Détail, avec le jeton du lien client |
| `POST` | `/api/projets/{id}/points` | Ajouter un point `{ titre, description }` |
| `POST` | `/api/projets/{id}/points/{pid}/remettre` | Remettre un point refusé à valider |
| `GET` | `/api/projets/{id}/points/{pid}/capture` | Capture jointe par le client |
| `GET` | `/api/projets/{id}/pv` | Procès-verbal PDF (recette terminée) |

Client (accès par le jeton du lien) :

| Méthode | Route | Rôle |
|---------|-------|------|
| `GET` | `/api/recette/{token}` | Points à valider |
| `POST` | `/api/recette/{token}/points/{pid}/decision` | Décision (multipart : `statut` = `ACCEPTE` ou `REFUSE`, `commentaire`, `capture`) |
| `GET` | `/api/recette/{token}/points/{pid}/capture` | Capture jointe |
| `GET` | `/api/recette/{token}/pv` | Procès-verbal PDF (recette terminée) |

## Tests

```bash
cd backend  && mvn verify                                  # JUnit 5 : règles, captures, PV, service, contrôleur
cd frontend && npx ng test --watch=false && npx ng build   # Vitest + build
cd frontend && npm start & npx cypress run                 # Cypress (serveur simulé, aucun back-end requis)
```

La CI GitHub Actions lance ces trois suites à chaque push.

## Structure

```
backend/src/main/java/fr/primspowa/feuvert/
  domain/    Statut, RecetteRules, CaptureValidator, PvContenu, PvLigne
  model/     Projet, PointRecette, Decision
  service/   RecetteService, PvPdf, Dtos
  web/       ProjetController, RecetteController, AdminTokenFilter, ApiExceptionHandler
backend/src/main/resources/db/migration/V1__init.sql
frontend/src/app/   projets.page.ts, recette.page.ts, api.service.ts, models.ts
frontend/cypress/e2e/
docs/       besoin, cahier des charges, user stories, stories techniques, documentation
```

## Limites connues

- Pas de signature électronique qualifiée : le PV atteste d'une acceptation en ligne par le lien secret, il n'identifie pas formellement la personne. Pour un enjeu juridique important, faire valider le modèle par un juriste.
- Un seul prestataire ; pas d'envoi du lien par e-mail (à copier à la main).
- Quiconque détient le lien client peut décider à la place du client : le transmettre par un canal sûr.
- Pas de notification au prestataire quand le client décide.

## Pistes suivantes

Notification par e-mail, plusieurs prestataires avec comptes, signature par code envoyé au client, export des décisions.

## Documentation

Étapes de conception dans [`docs/`](docs/). Guide d'utilisation et de maintenance : [`docs/06-documentation.md`](docs/06-documentation.md).

## Lancer avec RepoLaunch

Le dépôt est reconnu par [RepoLaunch](https://github.com/Prim-Spowa/RepoLaunch) comme un projet « Web Node + Docker » : un `package.json` à la racine, un `docker-compose.yml` et un script `start`.

Au clic sur Lancer, RepoLaunch :
1. démarre Docker puis la base PostgreSQL (`docker compose up -d --wait`, attend que la base réponde) ;
2. installe les dépendances (`npm ci` à la racine, qui installe aussi celles du front Angular) ;
3. lance `npm start` : vérification de Java 21 (`scripts/preflight.mjs`), puis l'API Spring Boot (port 8080) et le front Angular (port 4200) en parallèle ;
4. ouvre le navigateur sur l'adresse du front dès qu'elle apparaît dans les journaux.

Prérequis sur le PC : Git, Node.js 22+, Docker Desktop et un JDK 21 (`winget install EclipseAdoptium.Temurin.21.JDK`). Maven n'a pas besoin d'être installé : s'il est absent, `scripts/mvn.mjs` le télécharge une fois dans `.tools/`. Si Java manque, le lancement s'arrête avec un message qui indique quoi installer.

Les mêmes commandes à la main : `npm ci` puis `npm start` à la racine.

La base de FeuVert écoute sur le port 5434 de ton PC (et non 5432) pour ne pas entrer en conflit avec un PostgreSQL déjà installé. Si tu as déjà lancé une version précédente avec un mauvais mot de passe en mémoire, repars d'une base neuve : `docker compose down -v` puis relance.
