# 02 · Cahier des charges : FeuVert

## 1. Contexte et objectifs
Voir `01-besoin.md`. Objectif : formaliser la réception d'une livraison par un client non technique.

## 2. Périmètre
**Inclus (MVP)**
- Création d'une recette (projet, client, points).
- Lien secret pour le client.
- Décision par point : accepté / refusé, commentaire, capture facultative.
- Remise à valider d'un point refusé après correction.
- Clôture automatique et génération du PV en PDF.
- Journal des décisions.
- Interface Angular (prestataire et client), tests JUnit, Vitest et Cypress.

**Exclu du MVP**
- Comptes et multi-prestataires.
- Envoi d'e-mails et notifications.
- Signature électronique qualifiée.
- Pièces jointes autres que PNG ou JPEG.
- Recette partielle (clôture avec points refusés).

## 3. Fonctionnalités
| Id | Fonctionnalité | Règle principale |
|----|----------------|------------------|
| F1 | Créer une recette | Nom du projet et du client obligatoires ; jeton client aléatoire (192 bits) |
| F2 | Gérer les points | Ajout possible tant que la recette est ouverte ; ordre conservé |
| F3 | Décider | Accepté ou refusé ; un refus exige un commentaire (2000 caractères maximum) |
| F4 | Capture | PNG ou JPEG détecté par les octets, 2 Mo maximum, facultative |
| F5 | Corriger | Seul un point refusé peut être remis à valider ; seulement si la recette est ouverte |
| F6 | Clôturer | Quand tous les points (au moins un) sont acceptés, la recette est close ; plus de décision possible |
| F7 | PV PDF | Numéro `PV-AAAAMMJJ-id`, tableau des décisions, empreinte SHA-256 ; disponible seulement si la recette est close |
| F8 | Journal | Chaque décision est conservée dans la table `decision` |
| F9 | Accès prestataire | En-tête `X-Admin-Token` exigé si `ADMIN_TOKEN` est défini |

## 4. Contraintes
- Java 21, Spring Boot 3.5, PostgreSQL 16, Angular 22, OpenPDF, Cypress.
- Les routes client ne révèlent jamais le jeton ; un jeton inconnu donne « introuvable ».
- Les captures ne sont jamais interprétées comme du HTML (`X-Content-Type-Options: nosniff`, type issu de la détection).

## 5. Critères d'acceptation globaux
Voir les scénarios Gherkin de `03-user-stories.md`.
