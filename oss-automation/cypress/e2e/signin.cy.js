// STQA Day 29 - Cypress sign-in specification
// Sujal Pradeep Warke | Roll No. 150096724912 | Cohort MZ

describe('Sign-in', () => {

  beforeEach(() => {
    cy.visit('/login');
  });

  it('signs in with valid credentials and lands on the account page', () => {
    cy.get('[data-cy="username"]').type(Cypress.env('TEST_USERNAME'));
    cy.get('[data-cy="password"]').type(Cypress.env('TEST_PASSWORD'),
                                        { log: false });   // keep it out of the log
    cy.get('[data-cy="submit-login"]').click();

    cy.get('[data-cy="flash-success"]')
      .should('be.visible')
      .and('contain', 'You logged into a secure area');

    cy.location('pathname').should('eq', '/secure');
  });

  it('shows the account menu once signed in', () => {
    cy.get('[data-cy="username"]').type(Cypress.env('TEST_USERNAME'));
    cy.get('[data-cy="password"]').type(Cypress.env('TEST_PASSWORD'),
                                        { log: false });
    cy.get('[data-cy="submit-login"]').click();

    cy.get('[data-cy="account-menu"]').should('be.visible');
  });
});
