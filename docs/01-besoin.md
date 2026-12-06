# 01 · Besoin : FeuVert

## Origine
Idée n°3 du top 3 du 03/12/2026 (onglet « Top 3 projets » du Dojo quotidien), notée « J'aime ».
Ce projet ne vient pas d'une actualité de la veille : il répond à un besoin de l'objectif freelance d'Ali, **faire valider une livraison par un client non technique**.

## Problème
Après une livraison, la validation se fait par e-mails et messages dispersés. On ne sait plus qui a validé quoi ni quand, et en cas de litige (paiement, réclamation) il manque une preuve claire de la réception.

## Utilisateurs
- **Ali (freelance, prestataire)** : prépare la recette, envoie le lien, suit les retours, récupère le PV.
- **Client (non technique)** : teste chaque point et répond « accepté » ou « refusé » sans créer de compte.

## Objectif métier
Montrer un produit fullstack complet dans le portfolio et professionnaliser la fin de mission : une checklist partagée et un procès-verbal de recette daté.

## Décisions prises (issues du top 3)
- Stack imposée : Angular, Spring Boot, PostgreSQL, génération PDF, Cypress.
- Premier pas imposé : écrire les écrans et le modèle de données (projet, point de recette, décision).
- Effort annoncé : 3 week-ends. Groupe GitHub : `group-products-and-sites`.
- Dépôt existant : `Prim-Spowa/FeuVert`.

## Hypothèses (non validées, à confirmer)
- [Hypothèse] Un seul prestataire (Ali) : pas de comptes ni de multi-utilisateurs.
- [Hypothèse] Le client accède par un lien secret, sans compte ni mot de passe.
- [Hypothèse] Le PV est émis automatiquement quand le dernier point est accepté ; recette « tout ou rien ».
- [Hypothèse] Une capture facultative (PNG ou JPEG, 2 Mo) peut accompagner une décision.
- [Hypothèse] Pas d'envoi d'e-mail : le lien est copié et envoyé à la main.
- [Hypothèse] Valeur légale limitée : acceptation en ligne, sans signature électronique qualifiée.

## Critères de succès
- Le prestataire crée une recette et obtient un lien en moins d'une minute.
- Le client décide point par point depuis un téléphone, sans compte.
- Un refus est toujours expliqué.
- Le PV PDF daté est généré quand tout est accepté, avec une empreinte de contrôle.
