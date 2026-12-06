# 04 · Stories techniques : FeuVert

## Stack retenue
Imposée par le top 3 : Angular, Spring Boot (Java 21), PostgreSQL, génération PDF, Cypress.
Spring Boot 3.5.6 stable ; OpenPDF 2.0.3 pour le PDF (licence libre, pas de dépendance lourde). Alternative écartée : générer le PDF côté Angular, qui rendrait le document modifiable par le navigateur du client.

## Architecture
```
Angular (frontend/) ──HTTP /api──> Spring Boot (backend/)
  /            ProjetsPage            ├─ web     : ProjetController, RecetteController, AdminTokenFilter
  /recette/:t  RecettePage            ├─ service : RecetteService (transactions), PvPdf
                                      ├─ domain  : RecetteRules, CaptureValidator, PvContenu (pur Java)
                                      └─ model/repo : Projet, PointRecette, Decision + Flyway
```

## Modèle de données
`projet` (jeton client unique, statut OUVERT/CLOS, date de clôture) → `point_recette` (ordre, statut, commentaire, capture bytea) → `decision` (journal).

## Stories techniques
| Id | Story | Tâches | DoD | Estimation |
|----|-------|--------|-----|------------|
| T1 | Socle (US1) | pom, Flyway V1, entités, dépôts, `RecetteService.creerProjet` | Création testée | 0,5 j |
| T2 | Décisions (US2, US3) | `RecetteRules`, `CaptureValidator`, `RecetteService.decider` | Tests `RecetteRulesTest`, `CaptureValidatorTest`, `RecetteServiceTest` | 1 j |
| T3 | Clôture et PV (US4) | Clôture automatique, `PvContenu`, `PvPdf`, routes PDF | PDF commence par `%PDF` ; PV refusé si recette non close | 1 j |
| T4 | Correction et ajout (US5, US6) | `remettreAValider`, `ajouterPoint` | Interdits après clôture | 0,5 j |
| T5 | Protection (US7, US8) | `AdminTokenFilter`, gestion des erreurs, 404 sur jeton inconnu | Tests de contrôleur | 0,5 j |
| T6 | Interface (US1 à US8) | Pages prestataire et client, intercepteur de jeton | `ng build` et `ng test` verts | 1,5 j |
| T7 | E2E et livraison | Specs Cypress (serveur simulé), CI, README | CI verte | 1 j |

## Décisions de sécurité
- Jeton client : 24 octets aléatoires (`SecureRandom`), encodés en base64url.
- Capture : type déterminé par les octets du fichier, jamais par l'en-tête envoyé ; `nosniff` à la lecture.
- Comparaison du jeton d'administration en temps constant.
- Aucune donnée du client n'est renvoyée avec le jeton (le jeton n'est exposé qu'au prestataire).

## Risques
- Le lien secret équivaut à un mot de passe : un transfert du lien donne le droit de décider.
- Valeur juridique du PV limitée (pas de signature qualifiée).
