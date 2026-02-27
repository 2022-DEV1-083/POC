describe('ERP Healthcare E2E', () => {
  beforeEach(() => {
    cy.visit('/');
  });

  it('should display the dashboard with stats', () => {
    cy.contains('ERP Médical Centralisé');
    cy.contains('Tableau de Bord');
    cy.get('.stat-card').should('have.length', 3);
  });

  it('should navigate to patients list', () => {
    cy.contains('Patients').click();
    cy.url().should('include', '/patients');
    cy.contains('Gestion des Patients');
  });

  it('should navigate to stock', () => {
    cy.get('nav').contains('Stock & Pharmacie').click();
    cy.url().should('include', '/stock');
    cy.contains('Stock & Pharmacie');
  });
});
