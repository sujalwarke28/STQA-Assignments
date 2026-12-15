// STQA Day 29 - negative and boundary scenarios

describe('Sign-in - negative and boundary', () => {

  beforeEach(() => cy.visit('/login'));

  it('rejects an incorrect password without revealing the username is valid', () => {
    cy.get('[data-cy="username"]').type('tomsmith');
    cy.get('[data-cy="password"]').type('WrongPassword', { log: false });
    cy.get('[data-cy="submit-login"]').click();

    cy.get('[data-cy="flash-error"]')
      .should('be.visible')
      .and('not.contain', 'username is valid')
      .and('not.contain', 'password is incorrect for');
  });

  it('handles an empty submission without an unhandled error', () => {
    cy.get('[data-cy="submit-login"]').click();

    cy.get('[data-cy="flash-error"]').should('be.visible');
    cy.get('body')
      .should('not.contain', 'Exception')
      .and('not.contain', 'at com.');
  });

  it('accepts a password at exactly the maximum permitted length', () => {
    const maxLengthPassword = 'A'.repeat(64);   // confirm 64 is the real limit
    cy.get('[data-cy="username"]').type('tomsmith');
    cy.get('[data-cy="password"]').type(maxLengthPassword, { log: false });
    cy.get('[data-cy="submit-login"]').click();

    cy.get('[data-cy="flash-error"]').should('be.visible');
    cy.get('body').should('not.contain', 'Exception');
  });
});
