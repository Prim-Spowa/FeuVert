// Parcours du client : ces tests simulent le serveur (cy.intercept), aucun back-end n'est nécessaire.
const point = (id: number, ordre: number, titre: string, statut = 'A_VALIDER') => ({
  id, ordre, titre, description: null, statut, commentaire: null, aCapture: false, decideLe: null,
});
const projet = (statut: string, points: unknown[]) => ({
  id: 1, nom: 'Site vitrine', clientNom: 'Garage Dupont', description: null, statut, tokenClient: null, clotureLe: null, points,
});

describe('Recette côté client', () => {
  it('affiche les points à valider et l\'avancement', () => {
    cy.intercept('GET', '/api/recette/abc', projet('OUVERT', [point(11, 1, 'Formulaire de contact'), point(12, 2, 'Page tarifs')]));
    cy.visit('/recette/abc');
    cy.contains('Recette : Site vitrine');
    cy.get('[data-cy=avancement]').should('contain', '0 point(s) accepté(s) sur 2');
  });

  it('refuse un point : le commentaire est obligatoire', () => {
    cy.intercept('GET', '/api/recette/abc', projet('OUVERT', [point(11, 1, 'Formulaire de contact')]));
    cy.intercept('POST', '/api/recette/abc/points/11/decision', cy.spy().as('envoi'));
    cy.visit('/recette/abc');
    cy.get('[data-cy=refuser]').click();
    cy.get('[data-cy=confirmer-refus]').click();
    cy.get('[data-cy=erreur]').should('contain', 'Expliquez');
    cy.get('@envoi').should('not.have.been.called');
  });

  it('accepte le dernier point : la recette se termine et le PV est proposé', () => {
    cy.intercept('GET', '/api/recette/abc', projet('OUVERT', [point(11, 1, 'Formulaire', 'ACCEPTE'), point(12, 2, 'Page tarifs')]));
    cy.intercept('POST', '/api/recette/abc/points/12/decision', projet('CLOS', [point(11, 1, 'Formulaire', 'ACCEPTE'), point(12, 2, 'Page tarifs', 'ACCEPTE')])).as('decision');
    cy.visit('/recette/abc');
    cy.get('[data-cy=point-2] [data-cy=accepter]').click();
    cy.wait('@decision');
    cy.get('[data-cy=recette-terminee]').should('be.visible');
    cy.get('[data-cy=telecharger-pv]').should('have.attr', 'href', '/api/recette/abc/pv');
  });

  it('signale un lien invalide', () => {
    cy.intercept('GET', '/api/recette/zzz', { statusCode: 404, body: { error: 'Lien de recette invalide' } });
    cy.visit('/recette/zzz');
    cy.get('[data-cy=lien-invalide]').should('be.visible');
  });
});
