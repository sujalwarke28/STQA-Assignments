# Screenshot index

Every image submitted with this coursework, what it shows, and how it was
produced. All were captured on the submission machine on 15–16 December 2026.
None is a mock-up and none has been retouched except where a crop is stated.

Browser captures were taken with headless Chrome 158.0.8127.108 driven by
Selenium, using CDP `Emulation.setDeviceMetricsOverride` to set the viewport and
a device scale factor of 2 — which is why most are twice their nominal width.

## Automation framework

| Day | File | What it shows |
|---|---|---|
| 16 | `day16/failure-screenshot-masked.png` | The failure screenshot the framework writes on a failed UI test, with the password field blurred by the masking code. Captured with the login form still on screen, so the masking is actually visible. |
| 18 | `day18/failure-screenshot-masked-password.png` | The same mechanism in the Day 18 framework layout. |
| 18 | `day18/failure-screenshot-masked-password-CROP.png` | The card region of the above, cropped to the white card bounds (x 712–2707, y 199–1140, +40 px padding) for the figure in the Day 18 document. No pixels altered. |
| 27 | `day27/failure-screenshot-masked-password.png` | The capstone framework's masked failure screenshot. |
| 27 | `day27/failure-screenshot-masked-password-CROP.png` | The same crop treatment for the Day 27 figure. |
| — | `screenshots/testng-html-report-green-run.png` | TestNG's `index.html` report for the 13/13 green run. |
| — | `screenshots/testng-emailable-report-green-run.png` | TestNG's `emailable-report.html` for the same run: 13 total, 0 failed, 39,062 ms. See the note on the password string in `README.md`. |

## Performance (Day 21)

| File | What it shows |
|---|---|
| `day21/jmeter-dashboard-statistics.png` | The JMeter HTML dashboard's Statistics table for the workload run: 1,000 samples, 0 failures, 0.00 % error, avg 1.42 ms, max 14 ms, median 1.00, p90 2.00, p95 3.00, p99 4.00, 17.07 req/s, APDEX 1.000. Target was `127.0.0.1:8099`, a local static server — never a public site. |

## Responsive / cross-browser (Day 24)

| File | What it shows |
|---|---|
| `day24/day24-narrow-320px.png` | The OSS order summary page at a 320 px viewport. |
| `day24/day24-medium-768px.png` | The same page at 768 px. |
| `day24/day24-wide-1280px.png` | The same page at 1280 px. |

These three back DEF-OSS-0142: the coupon input and Apply button render 36 px
tall and the payment button 43 px, all below the 44 px touch-target minimum, at
every width.

## Exploratory testing (Day 23)

| File | What it shows |
|---|---|
| `day23/day23-session-page.png` | The local OSS order summary page as it stood during charter EXP-OSS-008. |

## CI/CD (Day 28)

All five were taken **signed out**, from a browser session with no GitHub
account, so no account menu, email address or private repository name appears in
any of them.

| File | What it shows |
|---|---|
| `day28/github-green-run-summary.png` | Run #1, `main` @ `91ca3de0`, push — success in 50 s. Step 9 "Publish failure screenshots" skipped. |
| `day28/github-red-run-summary.png` | Run #2, `ci-demo-red` @ `24cf4b9c`, pull_request — failure in 28 s at step 7, "Run UI tests (headless)". |
| `day28/github-red-run-pull-request.png` | Pull request #1 conversation view. |
| `day28/github-red-run-pr-checks.png` | Pull request #1 Checks tab: the failing check against commit `24cf4b9`. |
| `day28/github-actions-both-runs.png` | The Actions tab with both runs listed together — one red, one green. |
| `day28/github-actions-both-runs-crop.png` | The same image cropped to y 150–890 for the figure in the Day 28 document. No pixels altered. |

The pull request's "All checks have failed / Merging is blocked" merge box is
**not** here: it renders only for a signed-in user. The Checks tab capture shows
the same failing check against the same commit.

## Not screenshots

`day21/validation-html/content/pages/icon-apache.png` and the same file under
`day21/workload-html/` are part of JMeter's own bundled HTML dashboard assets,
not captures.
