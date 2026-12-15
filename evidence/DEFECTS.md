# Defects found by executing the submitted project

Sujal Pradeep Warke | Roll No. 150096724912 | Cohort MZ

Both defects below were found by the first genuine execution of `oss-automation/`.
Neither was visible to static review: the project's source files all parsed
cleanly with `javac`, which is what had previously been checked.

---

## DEF-OSS-0150 — Project does not compile: TestNG declared at test scope

| Field | Entry |
|---|---|
| **Defect ID** | DEF-OSS-0150 |
| **Summary** | `mvn clean compile` fails. `BaseTest` lives in `src/main/java` and uses TestNG annotations, but TestNG is declared `<scope>test</scope>`, so it is absent from the main compile classpath. |
| **Component** | oss-automation build configuration (`pom.xml`) |
| **Steps to reproduce** | 1. Check out the project as submitted. 2. Run `mvn clean compile`. |
| **Expected result** | The eight `src/main/java` sources compile; BUILD SUCCESS. |
| **Actual result** | BUILD FAILURE with three errors: `package org.testng does not exist` (BaseTest.java:5), `package org.testng.annotations does not exist` (BaseTest.java:6 and :7). |
| **Reproducibility** | 100% — the project cannot be built at all in its submitted state. |
| **Severity** | Critical. Nothing downstream can run: no test, no report, no CI pipeline. |
| **Priority** | Highest. |
| **Environment** | macOS 27.2 arm64, Maven 3.10.2, JDK 17.0.12 / 27.0.1.1, Selenium 4.27.0, TestNG 7.10.2 |
| **Resolution** | TestNG moved to compile scope in `pom.xml`, with a comment explaining why. `maven.compiler.release=17` was also set, replacing the `source`/`target` pair that triggered a "location of system modules is not set" warning. |
| **Why this resolution** | The alternative is to move `BaseTest` into `src/test/java`. That is arguably the cleaner architecture, but it contradicts the package structure documented in Day 18 Task 1 and repeated in the Day 27 README and artifact tables. Changing one line of build configuration is a smaller and more honest change than silently relocating a class two documents describe. |

---

## DEF-OSS-0151 — API tests fail under any group filter: `@BeforeClass` not marked `alwaysRun`

| Field | Entry |
|---|---|
| **Defect ID** | DEF-OSS-0151 |
| **Summary** | `mvn test -Dgroups=api` fails all six API tests. TestNG skips a configuration method under a group filter unless it is marked `alwaysRun = true`; all three API classes declare a plain `@BeforeClass`, so none of their setup ran. |
| **Component** | `src/test/java/com/sujalwarke/stqa/api/` — PostsGetTest, PostsCreateTest, PostsNegativeTest |
| **Steps to reproduce** | 1. Run `mvn clean test` — 13 of 13 pass. 2. Run `mvn clean test -Dgroups=api` — 6 of 6 fail. |
| **Expected result** | The same six API tests pass whether or not a group filter is applied. |
| **Actual result** | `PostsGetTest` fails with `IllegalArgumentException: Specification to merge with cannot be null` (its RequestSpecification was never built). `PostsCreateTest` and `PostsNegativeTest` fail with wrong status codes — `Expected status code <201> but was <403>`, `<404> but was <403>` — because `RestAssured.baseURI` was left at its library default of `http://localhost:8080`. |
| **Reproducibility** | 100%, and it affects `-Dgroups=smoke` too, since `PostsGetTest.getSinglePostReturnsDocumentedContract` is in the smoke group. |
| **Severity** | High. The failing command is the one the Day 28 CI workflow runs (`mvn -B test -Dgroups=api`), so the pipeline could never have gone green. |
| **Priority** | High. |
| **Diagnostic note** | The 403 responses were especially misleading. A Jenkins instance happened to be listening on `localhost:8080` of the run machine, so the misdirected requests reached a real server and were answered by its login redirect. A skipped setup method had silently pointed the API suite at an unrelated application on the same machine, and the symptom looked like an API returning wrong status codes. Had the port been closed, the failure would have been an obvious connection error. |
| **Resolution** | All three setup methods marked `@BeforeClass(alwaysRun = true)` — the same pattern `BaseTest` already used correctly for `@BeforeMethod`/`@AfterMethod`. Verified: 6 of 6 pass under `-Dgroups=api`, 3 of 3 under `-Dgroups=smoke`, 13 of 13 unfiltered. |
| **Evidence** | Failing run: `evidence/day20/run-1-groups-api-FAILING.txt`. Passing run after the fix: `evidence/day20/run-2-groups-api-pass.txt`. |

---

## Related: DEF-OSS-0142 (Day 24) re-measured, and its write-up corrected

DEF-OSS-0142 — all interactive controls below the 44 px minimum touch target — was
independently re-measured at all three breakpoints. **The defect stands.** The
Day 24 narrative sentence "every button and input on the page renders 36 px tall"
was an over-generalisation drawn from a stored *minimum*: the coupon input and the
Apply button are 36 px, and the Proceed-to-payment button is 43 px. All three are
below 44 px at all three widths, so the defect's severity, reproduction steps and
conclusion are unchanged. The sentence has been corrected in the Day 24 document.

Re-measurement: `evidence/day24/control-heights-recheck.json`, produced by
`evidence/day24/recheck_control_heights.py`.
