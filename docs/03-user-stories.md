# 03 · User stories : FeuVert

Priorisation MoSCoW. **Périmètre MVP = Must + Should.**

## Must

### US1 · Créer une recette
En tant que freelance, je veux créer une recette avec ses points, afin de la faire valider par mon client.
```gherkin
Scénario : création
  Quand je crée la recette « Site vitrine » pour « Garage Dupont » avec 2 points
  Alors la recette est « en cours » et un lien client est affiché
```

### US2 · Accepter un point
En tant que client, je veux accepter un point, afin de confirmer qu'il fonctionne.
```gherkin
Scénario : acceptation
  Étant donné un point « À valider »
  Quand je clique sur « Accepter »
  Alors le point passe à « Accepté » et l'avancement augmente
```

### US3 · Refuser un point en l'expliquant
En tant que client, je veux refuser un point avec un commentaire et une capture, afin de montrer le problème.
```gherkin
Scénario : refus sans commentaire
  Quand je confirme un refus sans commentaire
  Alors un message demande d'expliquer et rien n'est envoyé
Scénario : refus avec capture
  Quand je refuse avec un commentaire et une capture PNG
  Alors le point passe à « Refusé » et la capture est visible du prestataire
```

### US4 · Procès-verbal
En tant que client et prestataire, je veux un PV daté quand tout est accepté, afin d'avoir une preuve de réception.
```gherkin
Scénario : dernier point accepté
  Étant donné une recette dont tous les autres points sont acceptés
  Quand j'accepte le dernier point
  Alors la recette est terminée et le PV PDF est téléchargeable
Scénario : trop tôt
  Étant donné un point encore à valider
  Quand je demande le PV
  Alors la demande est refusée
```

## Should

### US5 · Corriger un point refusé
En tant que freelance, je veux remettre un point refusé en validation après correction, afin de faire revoir le client.
```gherkin
Scénario : remise à valider
  Étant donné un point refusé
  Quand je clique sur « Corrigé : remettre à valider »
  Alors le point repasse à « À valider »
```

### US6 · Ajouter un point
En tant que freelance, je veux ajouter un point à une recette ouverte.
```gherkin
Scénario : recette close
  Étant donné une recette terminée
  Quand j'essaie d'ajouter un point
  Alors l'ajout est refusé
```

### US7 · Accès protégé
En tant que freelance, je veux protéger mon espace par un jeton, afin que personne d'autre ne liste mes recettes.
```gherkin
Scénario : jeton absent
  Étant donné ADMIN_TOKEN défini
  Quand j'appelle /api/projets sans l'en-tête X-Admin-Token
  Alors la réponse est 401
```

### US8 · Lien invalide
En tant que client, je veux un message clair si mon lien est faux ou périmé.

## Could (hors MVP)
- US9 · Notification par e-mail au prestataire à chaque décision.
- US10 · Envoi du lien par e-mail.
- US11 · Signature par code reçu par e-mail.

## Won't (pour l'instant)
- Comptes multi-prestataires, clôture avec réserves, pièces jointes autres que images.
