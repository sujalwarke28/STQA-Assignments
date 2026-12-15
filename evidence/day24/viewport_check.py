"""Day 24 - real responsive checks against the local demo target.
Renders the page at three viewport widths with headless Chrome and records,
for each width, whether labels are clipped and whether the page scrolls
horizontally. Produces screenshots and a machine-read results table."""
import json, pathlib
from playwright.sync_api import sync_playwright

PAGE = pathlib.Path("/home/claude/deliverables/oss-automation/demo-target/order-summary.html").resolve()
OUT  = pathlib.Path("/home/claude/evidence/day24")
OUT.mkdir(parents=True, exist_ok=True)

WIDTHS = [("narrow", 320, 640), ("medium", 768, 900), ("wide", 1280, 900)]
results = []

with sync_playwright() as p:
    browser = p.chromium.launch(args=["--force-device-scale-factor=2"])
    for name, w, h in WIDTHS:
        page = browser.new_page(viewport={"width": w, "height": h},
                                device_scale_factor=2)
        page.goto(PAGE.as_uri())
        page.wait_for_load_state("networkidle")

        # Which labels are visually clipped? (rendered width < natural width)
        clipped = page.eval_on_selector_all(".line .label", """els => els.map(e => ({
            text: e.textContent.trim(),
            shown: Math.round(e.getBoundingClientRect().width),
            needed: Math.round(e.scrollWidth),
            clipped: e.scrollWidth > Math.ceil(e.getBoundingClientRect().width) + 1
        }))""")

        hscroll = page.evaluate(
            "() => document.documentElement.scrollWidth > window.innerWidth + 1")

        # Smallest interactive control, for the 44px touch-target rule
        controls = page.eval_on_selector_all("button, input", """els => els.map(e => {
            const r = e.getBoundingClientRect();
            return { tag: e.tagName.toLowerCase(),
                     w: Math.round(r.width), h: Math.round(r.height) };
        })""")
        min_h = min(c["h"] for c in controls) if controls else None

        shot = OUT / f"day24-{name}-{w}px.png"
        page.screenshot(path=str(shot), full_page=True)

        results.append({"breakpoint": name, "width": w, "clipped": clipped,
                        "horizontal_scroll": hscroll, "min_control_height": min_h,
                        "screenshot": shot.name})
        page.close()
    browser.close()

(OUT / "results.json").write_text(json.dumps(results, indent=2))
for r in results:
    bad = [c["text"] for c in r["clipped"] if c["clipped"]]
    print(f"{r['breakpoint']:7s} {r['width']:5d}px  hscroll={str(r['horizontal_scroll']):5s} "
          f"min_ctrl_h={r['min_control_height']}px  clipped={bad if bad else 'none'}")
