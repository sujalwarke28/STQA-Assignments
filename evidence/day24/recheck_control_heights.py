"""Day 24 re-check: per-control heights at each breakpoint.

The original results.json stored only the MINIMUM control height, which led the
Day 24 narrative to say 'every button and input renders 36 px'. This re-measures
each control individually so the claim can be stated exactly.
"""
import json, pathlib, sys
from selenium import webdriver
from selenium.webdriver.chrome.service import Service
from selenium.webdriver.chrome.options import Options

PAGE = pathlib.Path(sys.argv[1]).resolve()
DRIVER = pathlib.Path.home() / ".cache/selenium/chromedriver/mac-arm64/158.0.8127.107/chromedriver"

opts = Options(); opts.add_argument("--headless=new")
driver = webdriver.Chrome(service=Service(str(DRIVER)), options=opts)
out = []
try:
    for name, w, h in [("narrow",320,640), ("medium",768,900), ("wide",1280,900)]:
        driver.execute_cdp_cmd("Emulation.setDeviceMetricsOverride",
            {"width": w, "height": h, "deviceScaleFactor": 2, "mobile": False})
        driver.get(PAGE.as_uri())
        ctrls = driver.execute_script("""
            return [...document.querySelectorAll('button,input')].map(e => {
                const r = e.getBoundingClientRect();
                return {tag:e.tagName.toLowerCase(), id:e.id||null,
                        label:(e.textContent||e.value||'').trim().slice(0,24),
                        w:Math.round(r.width), h:Math.round(r.height)};})""")
        out.append({"breakpoint": name, "width": w, "controls": ctrls,
                    "min_height": min(c["h"] for c in ctrls),
                    "max_height": max(c["h"] for c in ctrls),
                    "all_below_44": all(c["h"] < 44 for c in ctrls),
                    "all_exactly_36": all(c["h"] == 36 for c in ctrls)})
finally:
    driver.quit()
pathlib.Path("control-heights-recheck.json").write_text(json.dumps(out, indent=2))
for r in out:
    print(f"{r['breakpoint']:7s} {r['width']:5d}px  min={r['min_height']} max={r['max_height']} "
          f"all<44={r['all_below_44']}  all==36={r['all_exactly_36']}")
    for c in r["controls"]:
        print(f"         {c['label']:22s} {c['w']:4d} x {c['h']:3d}")
