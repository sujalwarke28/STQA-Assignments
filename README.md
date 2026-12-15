# Software Testing & Quality Assurance (STQA) — Complete Submission

**Sujal Pradeep Warke** · Roll No. 150096724912 · Cohort MZ

Thirty days of coursework built around a single case study, the **Online Shopping
System (OSS)**: catalogue, cart, coupons, delivery charges, payment, orders and
refunds. Each day's homework is a PDF; the automation they describe is a working
Maven project; the runs that back them up are kept as raw output.

| Folder | What it holds |
|---|---|
| `Day 01 … Day 30 *.pdf` | The thirty homework documents |
| [`oss-automation/`](oss-automation/) | Selenium + TestNG + POM framework, REST Assured API tests, JMeter plan, Postman collection, Cypress specs, CI definitions |
| [`evidence/`](evidence/) | Console output, reports, dashboards and screenshots from runs that actually happened |
| `.github/workflows/test.yml` | The CI pipeline (Day 28) |

## Quick start

```bash
cd oss-automation
mvn clean test                 # full suite — 13 tests
mvn clean test -Dgroups=api    # REST Assured API tests — 6 tests
mvn clean test -Dgroups=smoke  # smoke subset — 3 tests
```

Browser drivers resolve automatically through Selenium Manager. No credential is
stored anywhere in this repository.

## Evidence

Start at [`evidence/README.md`](evidence/README.md). It indexes every run, states
the exact machine and tool versions used, and — just as importantly — lists what
is **not** evidenced and why.

Last verified run: **16 December 2026 — 13 of 13 passing** on macOS 27.2 (arm64),
JDK 17.0.12, Maven 3.10.2, Chrome 158.0.8127.108 with ChromeDriver 158.0.8127.107.

## Continuous integration

The workflow has run twice on GitHub-hosted runners, once deliberately green and
once deliberately red, to show the difference between `if: always()` and
`if: failure()` artifact uploads:

| Run | Branch | Result | Artifacts published |
|---|---|---|---|
| #1 | `main` | success, 50 s | `surefire-reports-1` |
| #2 | `ci-demo-red` (PR #1) | failure at the UI test step, 28 s | `screenshots-2` **and** `surefire-reports-2` |

Both runs, every step result and the artifact lists are in
[`evidence/day28/`](evidence/day28/). PR #1 is a demonstration and must not be
merged — its commit message says so.

## Defects found by running this project

Two defects were found the first time the project was genuinely executed, and
neither was visible to a static parse check. Both are written up in
[`evidence/DEFECTS.md`](evidence/DEFECTS.md):

- **DEF-OSS-0150** — `mvn compile` failed outright: `BaseTest` lives in
  `src/main/java` and uses TestNG, which was declared at test scope.
- **DEF-OSS-0151** — the API `@BeforeClass` methods lacked `alwaysRun = true`, so
  TestNG skipped them under a group filter and all six API tests failed under
  `mvn test -Dgroups=api` — the exact command this repository's CI runs.

## A note on honesty

Where a run could not be performed, this submission says so rather than
reconstructing it. The gaps are listed in `evidence/README.md`. A fabricated test
report would make every other claim here unverifiable, which is the opposite of
the point of the course.
