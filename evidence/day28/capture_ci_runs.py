"""Day 28 - capture GitHub Actions run evidence from the public API.

The repository is public, so run status, per-step conclusions and the names of
uploaded artifacts are all readable without a token. That is exactly the
evidence Day 28 needs: which steps ran, which failed, and which artifacts each
run published.

Usage:  python3 capture_ci_runs.py [output-prefix]
"""
import json, pathlib, sys, urllib.request, datetime

REPO = "sujalwarke28/STQA-Assignments"
API = f"https://api.github.com/repos/{REPO}"
OUT = pathlib.Path(__file__).parent


def get(url):
    req = urllib.request.Request(url, headers={
        "Accept": "application/vnd.github+json",
        "User-Agent": "stqa-evidence-capture"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)


def capture():
    runs = get(f"{API}/actions/runs?per_page=20")["workflow_runs"]
    report = []
    for run in runs:
        jobs = get(run["jobs_url"])["jobs"]
        arts = get(f"{API}/actions/runs/{run['id']}/artifacts")["artifacts"]
        report.append({
            "run_number": run["run_number"],
            "id": run["id"],
            "event": run["event"],
            "branch": run["head_branch"],
            "sha": run["head_sha"][:8],
            "status": run["status"],
            "conclusion": run["conclusion"],
            "created_at": run["created_at"],
            "html_url": run["html_url"],
            "jobs": [{
                "name": j["name"],
                "conclusion": j["conclusion"],
                "steps": [{"number": s["number"], "name": s["name"],
                           "conclusion": s["conclusion"]} for s in j.get("steps", [])],
            } for j in jobs],
            "artifacts": [{"name": a["name"], "size_bytes": a["size_in_bytes"],
                           "expired": a["expired"]} for a in arts],
        })
    return report


def render(report):
    lines = [f"### GitHub Actions run evidence for {REPO}",
             f"### Captured: {datetime.datetime.now():%Y-%m-%d %H:%M:%S} "
             f"(local) from the public GitHub REST API",
             ""]
    for r in report:
        lines += [
            "=" * 78,
            f"Run #{r['run_number']}  [{r['branch']}  {r['sha']}]  event={r['event']}",
            f"  status={r['status']}  conclusion={r['conclusion']}",
            f"  created={r['created_at']}",
            f"  url={r['html_url']}",
            "", "  Steps:"]
        for j in r["jobs"]:
            lines.append(f"    job: {j['name']}  ->  {j['conclusion']}")
            for s in j["steps"]:
                mark = {"success": "PASS", "failure": "FAIL",
                        "skipped": "skip", None: "-"}.get(s["conclusion"], s["conclusion"])
                lines.append(f"      {s['number']:>2}. [{mark:^4}] {s['name']}")
        lines += ["", "  Artifacts published by this run:"]
        if r["artifacts"]:
            for a in r["artifacts"]:
                lines.append(f"      - {a['name']}  ({a['size_bytes']:,} bytes)")
        else:
            lines.append("      (none)")
        lines.append("")
    return "\n".join(lines)


if __name__ == "__main__":
    prefix = sys.argv[1] if len(sys.argv) > 1 else "github-actions"
    rep = capture()
    (OUT / f"{prefix}-runs.json").write_text(json.dumps(rep, indent=2))
    text = render(rep)
    (OUT / f"{prefix}-runs.txt").write_text(text)
    print(text)
