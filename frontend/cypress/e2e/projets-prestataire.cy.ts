describe('Espace du prestataire', () => {
  it('crée une recette et affiche le lien à envoyer au client', () => {
    cy.intercept('GET', '/api/projets', []);
    cy.intercept('POST', '/api/projets', {
      statusCode: 201,
      body: {
        id: 1, nom: 'Site vitrine', clientNom: 'Garage Dupont', description: null, statut: 'OUVERT', tokenClient: 'tok123', clotureLe: null,
        points: [{ id: 11, ordre: 1, titre: 'Formulaire de contact', description: null, statut: 'A_VALIDER', commentaire: null, aCapture: false, decideLe: null }],
      },
    }).as('creer');
    cy.visit('/');
    cy.get('[data-cy=nom]').type('Site vitrine');
    cy.get('[data-cy=client]').type('Garage Dupont');
    cy.get('[data-cy=points]').type('Formulaire de contact');
    cy.get('[data-cy=creer]').click();
    cy.wait('@creer').its('request.body').should('deep.include', { nom: 'Site vitrine', clientNom: 'Garage Dupont' });
    cy.get('[data-cy=lien]').should('contain', '/recette/tok123');
  });

  it('signale un jeton d\'administration manquant', () => {
    cy.intercept('GET', '/api/projets', { statusCode: 401, body: { error: 'Accès réservé' } });
    cy.visit('/');
    cy.contains("Jeton d'administration manquant ou incorrect");
  });
});
