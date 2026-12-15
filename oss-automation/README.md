# OSS Automation Framework — STQA Capstone

Selenium WebDriver + TestNG + Page Object Model test framework, built across
Days 15–18 and extended in the Day 27 capstone, plus the API, performance,
CI and Cypress artefacts from Days 19–21, 28 and 29.

    Author:  Sujal Pradeep Warke
    Roll No: 150096724912
    Cohort:  MZ
    Course:  Software Testing & Quality Assurance (STQA)

## Prerequisites

| Component | Version       | Check with       |
|-----------|---------------|------------------|
| JDK       | 17 or later   | `java -version`  |
| Maven     | 3.8 or later  | `mvn -version`   |
| Chrome    | latest stable | `chrome://version` |
| Firefox   | latest stable | optional, for `-Dbrowser=firefox` |

Browser drivers are resolved automatically by **Selenium Manager** (built into
Selenium 4.6+). No manual driver download is required.

## Setup

    git clone <repository-url>
    cd oss-automation
    mvn clean install -DskipTests

## Configuration

All environment-dependent values live in `config/config.properties`. Any key can
be overridden from the command line without editing or committing a file:

    mvn clean test -Dbase.url=https://staging.example.test -Dheadless=true

**No credential is stored in this repository.** Secrets are supplied at run time
and, in CI, come from the pipeline's secret store.

## Running the tests

    mvn clean test                                # full suite
    mvn clean test -Dgroups=smoke                 # smoke only
    mvn clean test -Dgroups=ui                    # UI tests
    mvn clean test -Dgroups=api                   # REST Assured API tests
    mvn clean test -Dbrowser=firefox              # alternate browser
    mvn clean test -Dtest=CatalogNavigationTest   # single class

## Reports and evidence

    target/surefire-reports/index.html             TestNG HTML report
    target/surefire-reports/emailable-report.html  single-file summary
    target/surefire-reports/TEST-*.xml             consumed by CI
    target/screenshots/                            one PNG per failed test

## Project structure

    src/main/java/com/sujalwarke/stqa/
      core/    DriverFactory, BaseTest, ConfigReader
      pages/   LoginPage, CatalogPage, ItemDetailPage
      utils/   WaitUtils, ScreenshotUtils
    src/test/java/com/sujalwarke/stqa/
      tests/   FirstBrowserTest, LoginTest, LoginDataDrivenTest,
               CatalogNavigationTest
      api/     PostsGetTest, PostsCreateTest, PostsNegativeTest

    config/              config.properties
    jmeter/              Day 21 performance plan and run commands
    jmeter/local-target/ local HTTP target for Day 21 - never load-test a public site
    postman/             Day 19 collection and environment exports
    cypress/             Day 29 specs and config
    .github/workflows/   Day 28 GitHub Actions workflow
    Jenkinsfile          Day 28 Jenkins equivalent
    demo-target/         local page used for the Day 24 viewport checks

## Design decisions worth knowing

- **`ThreadLocal<WebDriver>`**, not a static field — a shared driver breaks
  silently and intermittently once the suite runs in parallel.
- **Explicit waits only.** No implicit wait is configured anywhere; mixing the
  two produces compounded, unpredictable timeouts.
- **Page objects contain no assertions.** They expose state and perform actions;
  the test decides what is correct.
- **Screenshots mask sensitive fields before capture**, and the capture is
  abandoned rather than taken unmasked if masking fails.

## Environment placeholders

    BASE_URL      target application URL
    TEST_USERNAME test account username
    TEST_PASSWORD test account password
    API_TOKEN     API bearer token, if required

## Verified on

Last full run: 16 December 2026 - 13 of 13 tests passing.

    macOS 27.2 (arm64)        JDK 17.0.12 (tests) / 27.0.1.1 (Maven)
    Maven 3.10.2              Selenium 4.27.0, TestNG 7.10.2
    Chrome 158.0.8127.108     ChromeDriver 158.0.8127.107 (Selenium Manager 0.4.27)

Console output for every run is in `../evidence/`.

Note: `FirstBrowserTest` is deliberately standalone - it creates its own driver
and is not listed in `testng.xml`, so it does not run as part of the suite. Run
it with `mvn clean test -Dtest=FirstBrowserTest`. It is headed by design, which
is why it is kept out of the headless CI suite.

## Known limitations

- Practice-site target; locators will change for a different application.
- The Firefox path in `DriverFactory` is implemented but has NOT been verified
  on a machine with Firefox installed; `-Dbrowser=firefox` fails at driver
  resolution if Firefox is absent.
- No parallel execution configured, though `DriverFactory` supports it.
- Real-device mobile testing is not covered.
- Visual regression is not covered.
