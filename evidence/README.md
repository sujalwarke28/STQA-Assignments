# Execution evidence

Sujal Pradeep Warke | Roll No. 150096724912 | Cohort MZ
Software Testing & Quality Assurance (STQA)

Everything in this folder was produced by a command that actually ran on the
submission machine on 15–16 December 2026. Nothing here is reconstructed,
illustrative or typed by hand. Where something could not be run, it is named as
not run, and why.

**Run machine:** macOS 27.2 (26B5101f), Apple silicon (arm64) · JDK 17.0.12 (tests)
and 27.0.1.1 (Maven) · Maven 3.10.2 · Google Chrome 158.0.8127.108 ·
ChromeDriver 158.0.8127.107 via Selenium Manager 0.4.27 · Node v24.4.1 ·
Apache JMeter · Selenium 4.27.0 · TestNG 7.10.2 · REST Assured 5.5.0

**Targets used:** `https://the-internet.herokuapp.com` (UI, a site published for
automation practice) · `https://jsonplaceholder.typicode.com` (API practice) ·
a local static server on `127.0.0.1:8099` for all performance work. No public
site was load-tested and no real credential appears anywhere in this folder.

---

## Index

| Folder | Day | Contents |
|---|---|---|
| `day15/` | 15 | Passing run, deliberate assertion failure, restored run, environment version record, dependency tree, browser-process check |
| `day16/` | 16 | Passing run (5 tests), deliberate bad-locator run showing `TimeoutException`, restored run, Surefire report, failure screenshot |
| `day17/` | 17 | Two consecutive full-suite runs, three browser-process checks |
| `day18/` | 18 | Four documented commands, the Firefox run that could not execute, deliberate failure producing a masked screenshot, suite re-verified after cleanup |
| `day19/` | 19 | Newman run output with per-assertion results, machine-readable JSON report |
| `day20/` | 20 | The failing `-Dgroups=api` run that exposed DEF-OSS-0151, the passing run after the fix, a deliberate body-assertion failure, restored run |
| `day21/` | 21 | JMeter validation, warm-up and workload runs; both HTML dashboards; raw `.jtl` results; aggregated statistics; local target description |
| `day23/` | 23 | Exploratory session notes, re-runnable probe script, raw observations, probe-run timing, page screenshot |
| `day24/` | 24 | Original viewport evidence (3 screenshots + results) **plus** a re-measurement of per-control heights |
| `day27/` | 27 | Two consecutive capstone runs, Surefire XML for each, flakiness comparison with per-test timings, post-run checks, masked failure screenshot |
| `day28/` | 28 | The two GitHub Actions runs (green on `main`, red on PR #1) with every step result, artifact list and screenshots; plus the local reproduction of both |
| `day29/` | 29 | Cypress spec syntax check and the selector-contract analysis explaining why the specs were not executed |
| `DEFECTS.md` | — | Full defect reports for DEF-OSS-0150 and DEF-OSS-0151, and the DEF-OSS-0142 re-measurement |
| `SCREENSHOTS.md` | — | Index of every image in this submission: what it shows and how it was captured |

---

## Headline results

| Day | Command | Result |
|---|---|---|
| 15 | `mvn clean test -Dtest=FirstBrowserTest` | 1/1 pass; deliberate failure showed `expected [The Internet Portal] but found [The Internet]`; restored to green |
| 16 | `mvn clean test -Dtest=LoginTest,LoginDataDrivenTest` | 5/5 pass; bad locator produced `TimeoutException ... By.id: flash-message (tried for 10 second(s) with 500 milliseconds interval)` |
| 17 | `mvn clean test` ×2 | 13/13 both runs (35.55 s, 36.58 s); no orphaned browser process at any of three checks |
| 18 | 4 commands | 13/13 default, 13/13 headless, 3/3 smoke; Firefox leg could not run; password field verified blurred in the failure screenshot |
| 19 | `newman run ...` | 5 requests, 15 assertions, 0 failed, 1.52 s total |
| 20 | `mvn clean test -Dgroups=api` | 6/6 fail before the fix, 6/6 pass after; REST Assured reported `JSON path userId doesn't match. Expected: <99> Actual: <1>` |
| 21 | JMeter, 50 users / 20 loops | 1,000 samples, **0 errors**, p90 2 ms, p95 3 ms, p99 4 ms, max 14 ms, 17.07 req/s |
| 23 | Exploratory session | 7 observations — 3 defects, 1 question, 3 notes — each backed by a re-runnable probe |
| 24 | Re-measurement | DEF-OSS-0142 confirmed; control heights are 36, 36 and 43 px (all < 44) |
| 27 | `mvn clean test` ×2 | 13/13 both runs, 1.8% apart; no orphans; no screenshot on either green run |
| 28 | 2 GitHub Actions runs + local reproduction | main: success, 50 s, `surefire-reports-1` only. PR #1: failure at step 7, 28 s, `screenshots-2` **and** `surefire-reports-2` |

---

## About the one password string you will find here

`SuperSecretPassword!` appears in `day17/surefire-emailable-report.html`,
`day17/surefire-index.html`, the two Day 27 Surefire XML files, in
`screenshots/testng-emailable-report-green-run.png`, in `LoginTest.java` and
`LoginDataDrivenTest.java`, and in the Day 17 document. **It is not a
credential of anyone's.** It is the demo password that
`the-internet.herokuapp.com` prints on its own login page, published by the
practice site for exactly this purpose. TestNG's emailable report prints
DataProvider arguments, which is why it reaches the report and the screenshot.

It is deliberately left unredacted rather than blacked out, because blacking it
out in one artifact while the source code and the Day 17 document necessarily
show it would be theatre, not security. **No real credential exists anywhere in
this submission.** `oss-automation/config/config.properties` holds none; the CI
pipeline reads `TEST_PASSWORD` from a GitHub repository secret and only ever
checks that it is non-empty; and the secret-masking behaviour itself is
demonstrated separately, on the browser screenshots for Days 16, 18 and 27,
where the password field is verifiably blurred.

---

## What is NOT evidenced here

These are gaps, stated plainly rather than papered over.

1. **Day 18 — the Firefox cross-browser run.** Firefox is not installed on the
   machine, so Selenium Manager could not obtain a geckodriver. The command was
   run and its genuine failure is kept in `day18/run-2-firefox-headless.txt`.
   Install Firefox and re-run; no code change is needed.

2. **Day 28 — the pull request's merge box.** Both GitHub Actions runs were
   executed and captured, so this gap is now closed except for one panel: the
   "All checks have failed / Merging is blocked" box renders only for a
   signed-in user, and the captures were taken anonymously so that no account
   details appear in them. `day28/github-red-run-pr-checks.png` shows the same
   failing check against the same commit.

3. **Day 23 — a personally-timed 20-minute session.** The findings are real and
   reproducible, but the recorded timing covers the probe run (1 min 31 s), not
   an uninterrupted human time box. See the honesty note in
   `day23/session-notes.md`.

4. **Day 23 — charter EXP-OSS-007 itself.** It explores refunds against a
   staging build with a payment-gateway sandbox. None of its four oracles exists,
   so it remains a designed, unexecuted charter. EXP-OSS-008 was run instead,
   against the one OSS artefact that does exist locally.

5. **Day 29 — a Cypress execution.** The specs depend on `data-cy` attributes
   that no available target implements. See `day29/cypress-spec-check.txt` for
   why forcing a green run was rejected.

6. **Day 22 — Jira screenshots.** No Jira instance was available; the work-item
   hierarchy is submitted as a diagram, which the homework permits.

7. **Day 25 — anything beyond the conceptual.** Deliberate. The finding described
   there is explicitly a fictional local-lab result, and no real target was
   probed at any point.

---

## Reproducing this

```bash
cd oss-automation
mvn clean test                      # full suite, 13 tests
mvn clean test -Dgroups=api         # API only, 6 tests
mvn clean test -Dgroups=smoke       # smoke only, 3 tests
mvn clean test -Dtest=FirstBrowserTest

npx newman run postman/STQA-Day19-Product-API.postman_collection.json \
    -e postman/jsonplaceholder-practice.postman_environment.json

# Day 21 — local target first, never a public site
cd jmeter/local-target && python3 -m http.server 8099 &
jmeter -n -t jmeter/oss-checkout-performance.jmx -Jhost=127.0.0.1 -Jport=8099 \
       -Jthreads=50 -Jrampup=50 -Jloops=20 \
       -l jmeter/results/workload.jtl -e -o jmeter/reports/workload-html
```
