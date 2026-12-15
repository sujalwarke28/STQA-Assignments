# Day 28 — how to produce the green run and the red run

Everything is prepared locally. The two commits exist; only the push and the
two Actions runs remain, and those need your GitHub account.

**Repository root is `oss-automation/`**, not the submission folder. GitHub
Actions only reads `.github/workflows/` at the repository root, and the workflow
lives at `oss-automation/.github/workflows/test.yml`.

## What is already done

```
$ git -C oss-automation log --oneline --all --graph
* 54fd249 (ci-demo-red) DO NOT MERGE: deliberately break one smoke assertion ...
* f3fd721 (main) README: record the verified toolchain, FirstBrowserTest ...
* a4b5bf4 OSS automation framework: Selenium + TestNG POM, REST Assured, CI workflow
```

`ci-demo-red` is rebased onto `main`, so the pull request diff is exactly one
file and one logical change:

```
$ git -C oss-automation diff main ci-demo-red --stat
 src/test/java/com/sujalwarke/stqa/tests/LoginTest.java | 5 ++++-
 1 file changed, 4 insertions(+), 1 deletion(-)
```

* `main` — the green baseline. Verified locally: API 6/6 pass, smoke 3/3 pass,
  no screenshot produced. See `local-green-run-reproduction.txt`.
* `ci-demo-red` — one assertion in `LoginTest` changed to a string the
  application never returns. Verified locally: API 6/6 pass, smoke 1 of 3 fails,
  one screenshot produced. See `local-red-run-reproduction.txt`.

The commit author is set to `Sujal Pradeep Warke
<sujalwarke@users.noreply.github.com>`. That noreply address is a placeholder so
that your real email is not published in a public repository. To use your own
GitHub noreply address instead, take it from GitHub → Settings → Emails and run:

```bash
cd oss-automation
git config user.email "YOUR-ID+username@users.noreply.github.com"
git commit --amend --reset-author --no-edit          # on each branch
```

## Step 1 — create the repository and push

```bash
cd "oss-automation"

# Create an EMPTY repo on github.com first (no README, no .gitignore), then:
git remote add origin git@github.com:<your-username>/oss-automation.git
git push -u origin main
```

## Step 2 — add the secret the workflow requires  ← do this before anything else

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

GitHub → your repo → Settings → Secrets and variables → Actions → New repository
secret:

| Name | Value |
|---|---|
| `TEST_PASSWORD` | any non-empty placeholder, e.g. `not-a-real-secret` |

A placeholder is correct here. The UI tests use the practice site's own published
demo credentials, so this secret is only ever checked for *presence* — it
demonstrates the secret-handling pattern without putting a real credential in
GitHub. Optionally also add repository **variables** `BASE_URL` and
`API_BASE_URL`; if you leave them unset the run still works, because
`ConfigReader` treats a blank `-D` override as absent and falls back to
`config/config.properties`.

## Step 3 — capture the GREEN run

Actions → "STQA Automation Suite" → the run for `main`. Capture:

1. The run summary page — green tick, all steps passed.
2. **The Artifacts panel.** It must show `surefire-reports-<n>` and
   **no** `screenshots-<n>`.

Save as `evidence/day28/github-green-run-summary.png` and
`evidence/day28/github-green-run-artifacts.png`.

## Step 4 — capture the RED run

```bash
git push -u origin ci-demo-red
```

`ci-demo-red` is not in the workflow's `push` branch list (`main`, `develop`), so
pushing the branch alone will not start a run. Open a **pull request from
`ci-demo-red` into `main`** — the workflow's `pull_request` trigger starts it.
This is also the better demonstration, because the PR page shows the failing
check blocking the merge.

Capture:

1. The PR page showing the failed check and the blocked merge button.
2. The run summary showing which step failed and the assertion message.
3. **The Artifacts panel.** It must show **both** `surefire-reports-<n>` **and**
   `screenshots-<n>`.

Save as `github-red-run-pr.png`, `github-red-run-summary.png`,
`github-red-run-artifacts.png`.

**The artifacts panel is the whole point.** `surefire-reports` appears on both
runs because its step is `if: always()`; `screenshots` appears only on the red
run because its step is `if: failure()`. A pipeline that uploaded reports only on
success would lose the report precisely when it is needed.

## Step 5 — close the loop

Close the pull request **without merging** and delete the branch. The commit
message on `ci-demo-red` says `DO NOT MERGE` for this reason.

## Step 6 — redaction before the screenshots go in the submission

Blur or crop: any organisation or account name you do not want published, any
internal hostname in the logs, and the runner's IP if shown. The repository name
and your own username are fine to leave.
