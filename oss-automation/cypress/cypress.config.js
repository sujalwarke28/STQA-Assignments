const { defineConfig } = require('cypress');

module.exports = defineConfig({
  e2e: {
    baseUrl: process.env.CYPRESS_BASE_URL || 'http://localhost:8080',
    specPattern: 'cypress/e2e/**/*.cy.js',
    video: false,                 // videos record typed input; off by default
    screenshotOnRunFailure: true,
    defaultCommandTimeout: 10000
  },
  env: {
    // Supplied at run time, never committed:
    //   CYPRESS_TEST_USERNAME=... CYPRESS_TEST_PASSWORD=... npx cypress run
    TEST_USERNAME: process.env.CYPRESS_TEST_USERNAME || '',
    TEST_PASSWORD: process.env.CYPRESS_TEST_PASSWORD || ''
  }
});
