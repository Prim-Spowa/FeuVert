# 06 · Documentation : FeuVert

## Guide utilisateur : prestataire

1. Ouvrir l'application (`http://localhost:4200`). Si le serveur exige un jeton d'administration, le saisir dans le champ prévu.
2. Dans « Nouvelle recette », saisir le projet, le client et les points à valider (un par ligne), puis « Créer ».
3. Copier le **lien à envoyer au client** (bouton « Copier ») et le lui transmettre par un canal sûr.
4. Suivre l'avancement : chaque point passe à « Accepté » ou « Refusé » ; les commentaires et captures du client s'affichent.
5. Pour un point refusé : corriger, puis « Corrigé : remettre à valider ».
6. Quand tout est accepté, la recette est « Terminée » : « Télécharger le procès-verbal (PDF) ».

## Guide utilisateur : client
1. Ouvrir le lien reçu. Aucun compte n'est nécessaire.
2. Pour chaque point, vérifier le résultat puis cliquer sur « Accepter », ou sur « Refuser… » : expliquer le problème (obligatoire) et joindre une capture si utile (PNG ou JPEG, 2 Mo maximum).
3. Un point refusé reviendra à valider quand le prestataire l'aura corrigé : rouvrir le même lien.
4. Quand le dernier point est accepté, le procès-verbal est proposé en téléchargement.

## Documentation technique

### Cycle de vie d'une recette
`OUVERT` → (décisions) → `CLOS` dès que tous les points sont `ACCEPTE`. Une recette `CLOS` n'accepte plus ni décision, ni ajout de point, ni remise à valider.

### Décision (`RecetteService.decider`)
1. Recherche du projet par jeton (404 si inconnu) ; refus (409) si déjà clos.
2. `RecetteRules.verifierDecision` (statut valide, commentaire obligatoire pour un refus) puis `CaptureValidator.verifier` (taille, type réel) → 400 si invalide.
3. Mise à jour du point, écriture d'une ligne dans `decision`.
4. Si `RecetteRules.toutAccepte` : `Projet.cloturer(maintenant)`.
Le tout dans une transaction : une erreur n'enregistre rien.

### Procès-verbal
`PvContenu` rassemble les lignes ; `PvPdf.generer` produit le PDF avec une police standard (accents Windows-1252). L'empreinte SHA-256 couvre le numéro, le projet, le client, la date et chaque ligne (titre, statut, commentaire, date). Le PDF est régénéré à la demande à partir des données stockées : si une décision était modifiée en base, l'empreinte changerait.

### Base de données
Migration Flyway `V1__init.sql`. Hibernate en mode `validate` : toute évolution passe par une nouvelle migration `V2__...sql`.

### Ajouter un statut ou une règle
1. Modifier `Statut` et `RecetteRules` (avec leurs tests).
2. Mettre à jour `PvPdf.libelle` et `statutLabel` (frontend).

### Dépannage
| Symptôme | Cause probable |
|----------|----------------|
| 401 sur `/api/projets` | `ADMIN_TOKEN` défini côté serveur : saisir le jeton dans l'interface |
| « Lien de recette invalide » | Jeton erroné ou recette supprimée |
| 413 à l'envoi d'une capture | Fichier de plus de 2 Mo (limite serveur 3 Mo en multipart) |
| 409 sur une décision | La recette est déjà terminée |
