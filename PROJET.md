# PROJET : FeuVert

- **Étape** : Livré (MVP v0.1.0)
- **Origine** : top 3 du 03/12/2026, idée n°3, notée « J'aime »
- **Dépôt** : https://github.com/Prim-Spowa/FeuVert
- **Groupe GitHub** : `group-products-and-sites`

## Décisions
- Stack : Spring Boot 3.5.6 / Java 21, PostgreSQL 16, Angular 22, OpenPDF, Cypress (imposée par le top 3).
- Règles de recette en Java pur (`domain/`) ; PV régénéré à la demande avec empreinte SHA-256.

## Hypothèses à confirmer
- Un seul prestataire, client sans compte (lien secret).
- Recette « tout ou rien » : le PV n'existe que si tous les points sont acceptés.
- Pas d'e-mail ; valeur juridique limitée (pas de signature qualifiée).

## Vérifications faites
- Frontend : `ng build` et `ng test` (12 tests) verts.
- Règles `domain/` : compilées avec `javac`, 12 cas rejoués hors Maven, tous OK.
- Backend Spring (JPA, Flyway, contrôleurs, PDF OpenPDF) et tests JUnit : écrits mais **non exécutés** (Maven Central inaccessible depuis l'environnement de création). Specs Cypress écrites mais non exécutées (binaire non téléchargeable). La CI GitHub Actions les exécutera au premier push.

## Prochaines actions
- Vérifier la CI, corriger si besoin.
- Notification e-mail, signature par code, multi-prestataires.
