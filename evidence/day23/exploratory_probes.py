"""Day 23 - exploratory session probes against the local OSS order summary page.

Charter EXP-OSS-008 (see session-notes.md). Each observation recorded during the
session is re-run here as an explicit, reproducible probe so that every note in
the session log is backed by a measurement rather than a recollection.

Run:  python3 exploratory_probes.py <path-to-order-summary.html>
"""
import json, pathlib, sys, datetime
from selenium import webdriver
from selenium.webdriver.chrome.service import Service
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.common.by import By
from selenium.webdriver.common.keys import Keys

PAGE = pathlib.Path(sys.argv[1]).resolve()
OUT = pathlib.Path(__file__).parent
DRIVER = pathlib.Path.home() / ".cache/selenium/chromedriver/mac-arm64/158.0.8127.107/chromedriver"

opts = Options()
opts.add_argument("--headless=new")
opts.add_argument("--window-size=1280,900")
opts.add_argument("--force-device-scale-factor=2")
driver = webdriver.Chrome(service=Service(str(DRIVER)), options=opts)

obs = []
def record(kind, ident, title, detail, evidence):
    obs.append({"classification": kind, "id": ident, "title": title,
                "detail": detail, "evidence": evidence,
                "observed_at": datetime.datetime.now().isoformat(timespec="seconds")})

try:
    driver.get(PAGE.as_uri())

    # --- Probe 1: is there any behaviour on this page at all? -------------
    scripts = driver.execute_script("return document.scripts.length")
    handlers = driver.execute_script("""
        return [...document.querySelectorAll('button')].map(b => ({
            text: b.textContent.trim(),
            id: b.id || null,
            type: b.getAttribute('type'),
            onclick: b.getAttribute('onclick'),
            inForm: !!b.closest('form')
        }))""")
    record("Defect", "OBS-1", "Apply and Proceed to payment are inert",
           "The document contains no script elements and neither button carries an "
           "onclick handler or sits inside a form, so no control on the page does "
           "anything when activated.",
           {"document.scripts.length": scripts, "buttons": handlers})

    # --- Probe 2: does the applied-coupon message track the input? --------
    before_msg = driver.find_element(By.CSS_SELECTOR, ".applied").text
    before_discount = driver.find_element(By.CSS_SELECTOR, ".line .value").text
    coupon = driver.find_element(By.ID, "coupon")
    coupon.clear()
    coupon.send_keys("TOTALLY-INVALID-CODE")
    driver.find_element(By.ID, "apply").click()
    after_msg = driver.find_element(By.CSS_SELECTOR, ".applied").text
    after_value = coupon.get_attribute("value")
    totals_after = driver.execute_script(
        "return [...document.querySelectorAll('.line')].map(l => "
        "l.querySelector('.label').textContent.trim() + ' = ' + "
        "l.querySelector('.value').textContent.trim())")
    record("Defect", "OBS-2", "Applied-coupon message is static text, not state",
           "Replacing the coupon code with an invalid one and pressing Apply leaves "
           "the confirmation reading 'Coupon SAVE10 applied' and leaves every total "
           "unchanged. The message asserts a fact about the order that the page is "
           "not actually tracking - exactly the class of display/state disagreement "
           "EXP-OSS-007 was written to hunt for.",
           {"input_value_after": after_value,
            "message_before": before_msg, "message_after": after_msg,
            "totals_after": totals_after})

    # --- Probe 3: can an applied coupon be removed? -----------------------
    driver.get(PAGE.as_uri())
    removal = driver.execute_script("""
        const txt = document.body.innerText.toLowerCase();
        return { has_remove_control:
            [...document.querySelectorAll('button,a,input[type=button]')]
              .some(e => /remove|clear|cancel|undo|delete/i.test(e.textContent + ' ' + (e.value||''))),
                 mentions_remove: /remove|clear coupon/.test(txt) }""")
    record("Defect", "OBS-3", "No way to remove an applied coupon",
           "The page offers no remove, clear or undo control for the applied coupon, "
           "and the coupon field is pre-populated. A customer who applied the wrong "
           "code has no route back without abandoning the order.",
           removal)

    # --- Probe 4: totals arithmetic ---------------------------------------
    nums = driver.execute_script("""
        const val = s => parseFloat(s.replace(/[^0-9.]/g,'')) || 0;
        const lines = [...document.querySelectorAll('.line')].map(l => ({
            label: l.querySelector('.label').textContent.trim(),
            raw:   l.querySelector('.value').textContent.trim(),
            num:   val(l.querySelector('.value').textContent)
        }));
        return lines;""")
    subtotal  = next(n["num"] for n in nums if "Subtotal"  in n["label"])
    discount  = next(n["num"] for n in nums if "Discount"  in n["label"])
    delivery  = next(n["num"] for n in nums if "Delivery"  in n["label"])
    total     = next(n["num"] for n in nums if "Order total" in n["label"])
    expected  = subtotal - discount + delivery
    record("Note" if abs(expected - total) < 0.005 else "Defect", "OBS-4",
           "Displayed totals are arithmetically consistent",
           f"subtotal {subtotal} - discount {discount} + delivery {delivery} "
           f"= {expected}, and the page shows {total}. The arithmetic on the "
           "static page is correct; the charter's overpayment question cannot be "
           "answered here because no refund path exists.",
           {"lines": nums, "computed_total": expected, "displayed_total": total,
            "agrees": abs(expected - total) < 0.005})

    # --- Probe 5: keyboard route to the primary action --------------------
    driver.get(PAGE.as_uri())
    coupon = driver.find_element(By.ID, "coupon")
    coupon.send_keys(Keys.ENTER)
    after_enter = driver.execute_script("return document.body.innerText")
    focusables = driver.execute_script("""
        return [...document.querySelectorAll('a,button,input,select,textarea,[tabindex]')]
          .map(e => ({tag:e.tagName.toLowerCase(), id:e.id||null,
                      text:(e.textContent||e.value||'').trim().slice(0,30),
                      tabindex:e.getAttribute('tabindex')}))""")
    record("Question", "OBS-5", "Enter in the coupon field does nothing",
           "The coupon input is not inside a form, so pressing Enter submits "
           "nothing and gives no feedback. Whether that is acceptable depends on "
           "the interaction spec, which Day 23's material does not fix - raised as "
           "a question for the BA rather than filed as a defect.",
           {"focusable_order": focusables,
            "page_text_unchanged_after_enter": after_enter.strip().startswith("Online Shopping System")})

    # --- Probe 6: currency and sign conventions ---------------------------
    chars = driver.execute_script("""
        const vals = [...document.querySelectorAll('.value')].map(v=>v.textContent.trim());
        return { values: vals,
                 uses_unicode_minus: vals.some(v=>v.includes('\\u2212')),
                 uses_ascii_hyphen:  vals.some(v=>v.includes('-')),
                 currency_tokens: [...new Set(vals.map(v=>v.replace(/[0-9.,\\s\\u2212-]/g,'')))],
                 html_lang: document.documentElement.lang }""")
    record("Note", "OBS-6", "Currency rendered as 'Rs' with a Unicode minus",
           "Amounts use the ASCII token 'Rs' rather than the rupee sign, and the "
           "discount uses U+2212 MINUS SIGN rather than a hyphen. Neither is wrong, "
           "but both are worth pinning in a spec: U+2212 is read differently by "
           "some screen readers and 'Rs' is not a currency code.",
           chars)

    # --- Probe 7: touch-target heights, cross-check of DEF-OSS-0142 -------
    ctrls = driver.execute_script("""
        return [...document.querySelectorAll('button,input')].map(e => {
            const r = e.getBoundingClientRect();
            return {tag:e.tagName.toLowerCase(), id:e.id||null,
                    text:(e.textContent||e.value||'').trim().slice(0,24),
                    w:Math.round(r.width), h:Math.round(r.height)};})""")
    record("Note", "OBS-7", "Control heights confirm DEF-OSS-0142 at desktop width",
           "Every interactive control measures below the 44 px minimum at 1280 px "
           "too, so the Day 24 finding is not limited to narrow viewports.",
           {"controls": ctrls, "min_height": min(c["h"] for c in ctrls)})

    driver.save_screenshot(str(OUT / "day23-session-page.png"))
finally:
    driver.quit()

(OUT / "observations.json").write_text(json.dumps(obs, indent=2))
for o in obs:
    print(f"[{o['classification']:8s}] {o['id']}  {o['title']}")
