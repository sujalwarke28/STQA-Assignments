# Day 28 — the procedure that produced the green run and the red run

This was written as a plan and is kept as a record. **Every step below was
carried out on 15–16 December 2026.** Both runs exist; the evidence captured
from them is listed at the end.

Repository: **https://github.com/sujalwarke28/STQA-Assignments** (public).

**The repository root is the submission folder**, not `oss-automation/`. GitHub
Actions reads `.github/workflows/` only at the repository root, so the workflow
lives at `.github/workflows/test.yml` and every `run` step is executed inside
the Maven project via:

```yaml
defaults:
  run:
    working-directory: oss-automation
```

Action steps (`checkout`, `setup-java`, `upload-artifact`) are *not* affected by
that default, so their paths are written relative to the workspace root
(`oss-automation/target/surefire-reports/`, `oss-automation/target/screenshots/`).

## Commits

```
$ git log --oneline --all --graph --decorate
* 91ca3de (origin/main, main) evidence: JMeter dashboard and TestNG report screenshots, CI run capture tool
| * 24cf4b9 (origin/ci-demo-red, ci-demo-red) DO NOT MERGE: deliberately break one smoke assertion for the Day 28 red run
|/
* 4d77e0f STQA complete submission: 30 homework documents, automation project, execution evidence
```

`ci-demo-red` branches from `4d77e0f`, so the pull request diff is exactly one
file and one logical change:

```
$ git diff main...ci-demo-red --stat
 oss-automation/src/test/java/com/sujalwarke/stqa/tests/LoginTest.java | 5 ++++-
 1 file changed, 4 insertions(+), 1 deletion(-)
```

* `main` — the green baseline. Verified locally before the push: API 6/6 pass,
  smoke 3/3 pass, no screenshot produced. See `local-green-run-reproduction.txt`.
* `ci-demo-red` — one assertion in `LoginTest` changed to a string the
  application never returns. Verified locally: API 6/6 pass, 1 of 3 smoke tests
  fails, one screenshot produced. See `local-red-run-reproduction.txt`.

The commit author is `Sujal Pradeep Warke <sujalwarke28@users.noreply.github.com>`.
The GitHub noreply address is used deliberately so that no real email address is
published in a public repository.

## Step 1 — push `main`  ✅ done

```bash
git remote add origin https://github.com/sujalwarke28/STQA-Assignments.git
git push -u origin main
```

Pushing `main` matched the workflow's `push` branch list and started **run #1**.

## Step 2 — add the secret the workflow requires  ✅ done, before the push

The workflow has a fail-fast step:

```yaml
- name: Verify required secrets are present
  run: |
    if [ -z "$TEST_PASSWORD" ]; then
      echo "TEST_PASSWORD is not set - failing fast"
      exit 1
    fi
```

**Without this secret even `main` goes red**, and it goes red at the wrong step —
which would not demonstrate anything about test failure.

GitHub → repo → Settings → Secrets and variables → Actions → New repository
secret:

| Name | Value |
|---|---|
| `TEST_PASSWORD` | a non-empty placeholder |

A placeholder is correct here. The UI tests use the practice site's own
*published* demo credentials, so this secret is only ever checked for
*presence* — it demonstrates the secret-handling pattern without putting a real
credential in GitHub. No real credential is stored in this repository, in any
committed file, or in any screenshot in this folder.

## Step 3 — the GREEN run  ✅ run #1

`main` @ `91ca3de0`, event `push`, conclusion **success**, 50 s.

| Step | Result |
|---|---|
| 4. Compile | pass |
| 5. Verify required secrets are present | pass |
| 6. Run unit and API tests | pass |
| 7. Run UI tests (headless) | pass |
| 8. Publish test report (`if: always()`) | pass |
| 9. Publish failure screenshots (`if: failure()`) | **skipped** |

Artifacts published: `surefire-reports-1` (55,555 bytes) — and **no**
`screenshots-*`.

## Step 4 — the RED run  ✅ run #2

```bash
git push -u origin ci-demo-red
```

`ci-demo-red` is not in the workflow's `push` branch list (`main`, `develop`), so
pushing the branch alone started no run — confirmed, no run appeared. Opening a
**pull request from `ci-demo-red` into `main`** fired the `pull_request` trigger.

`ci-demo-red` @ `24cf4b9c`, event `pull_request` (#1), conclusion **failure**, 28 s.

| Step | Result |
|---|---|
| 6. Run unit and API tests | pass |
| 7. Run UI tests (headless) | **FAIL** |
| 8. Publish test report (`if: always()`) | pass |
| 9. Publish failure screenshots (`if: failure()`) | **pass** |

Artifacts published: `screenshots-2` (30,709 bytes) **and**
`surefire-reports-2` (60,979 bytes).

**The artifact list is the whole point.** `surefire-reports` appears on both runs
because its step is `if: always()`; `screenshots` appears only on the red run
because its step is `if: failure()`. A pipeline that uploaded reports only on
success would lose the report precisely when it is needed.

## Step 5 — close the loop

Close pull request **#1 without merging** and delete the `ci-demo-red` branch.
The commit message on that branch says `DO NOT MERGE` for exactly this reason.
Leaving it open is harmless, but it should not be merged: it would make `main`
permanently red.

## Step 6 — redaction

The captures were taken **signed out**, from a browser with no session, so no
account menu, email address or private repository name appears in any of them.
The repository name and the GitHub username are public information and are left
visible.

## Why the Actions tab now shows more than two runs

The two runs described above are **#1** (`main` @ `91ca3de0`) and **#2**
(`ci-demo-red` @ `24cf4b9c`), and they are identified by run number and commit
SHA everywhere in this submission. Runs numbered higher than #2 are later pushes
of this evidence itself to `main`; each is green and none changes any test. The
captures below are a point-in-time snapshot taken just after run #2 finished,
which is why they show exactly two runs.

## What was captured

| File | What it shows |
|---|---|
| `github-actions-runs.txt` / `.json` | Status, every step result and the artifact list of both runs, read back from the public GitHub REST API |
| `capture_ci_runs.py` | The script that produced those two files — unauthenticated, no token |
| `github-green-run-summary.png` | Run #1, full page |
| `github-red-run-summary.png` | Run #2, full page |
| `github-red-run-pull-request.png` | PR #1 conversation view |
| `github-red-run-pr-checks.png` | PR #1 Checks tab — failing check against `24cf4b9` |
| `github-actions-both-runs.png` | Actions tab with both runs side by side |
| `github-actions-both-runs-crop.png` | The same, cropped for the figure in the Day 28 document |

### One thing that is *not* here

The pull request's merge box — the "All checks have failed / Merging is blocked"
panel — renders only for a signed-in user, and these captures were taken
anonymously. The Checks tab capture shows the same failing check against the
same commit, which is the same fact from the other side.
