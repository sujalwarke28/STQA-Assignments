# Day 23 — exploratory session record

**Tester:** Sujal Pradeep Warke (Roll No. 150096724912, Cohort MZ)
**Date:** 16 December 2026
**Machine:** macOS 27.2 (arm64), Chrome 158.0.8127.108, ChromeDriver 158.0.8127.107

---

## Why this is EXP-OSS-008 and not EXP-OSS-007

Charter **EXP-OSS-007** in the Day 23 document explores *order cancellation and
refund* against "Staging, build 4.2.0-rc3, payment gateway sandbox", using four
oracles: the gateway capture amount, the stored order total, the refund amount
shown to the customer, and the refund amount in the gateway log.

**That session could not be run.** The Online Shopping System is the written case
study for this course; there is no deployed OSS build, no staging environment and
no payment-gateway sandbox on this machine or available to it. There is no
cancellation path, no refund endpoint and no gateway log, so not one of the four
oracles exists. Running some other session and labelling it EXP-OSS-007 would be
inventing evidence, so EXP-OSS-007 remains a *designed, unexecuted* charter — which
is what the Day 23 homework actually asks for.

What *does* exist locally is the OSS order summary page used on Day 24
(`oss-automation/demo-target/order-summary.html`): the coupon, discount, delivery
and order-total surface. A real, time-boxed session was run against it under a
charter written to fit it.

## Charter EXP-OSS-008

| Field | Entry |
|---|---|
| Charter ID | EXP-OSS-008 |
| Charter | Explore the order summary surface — coupon entry, discount presentation and total arithmetic — to discover disagreements between what the page displays and what it is actually tracking |
| Area | Checkout presentation and coupon handling |
| Time box | 20 minutes |
| Tester | Sujal Pradeep Warke |
| Environment | Local static page, `demo-target/order-summary.html`, headless Chrome 158 at 1280 px |
| Oracles | The displayed line items must be arithmetically consistent; a confirmation message must reflect the state it claims to describe; a control that is presented as actionable must act |
| Out of scope | Refunds and cancellation (no implementation exists); payment capture; anything requiring a server |

## Session timing — read this carefully

`session-timing.txt` records **00:06:21 to 00:07:52 IST, i.e. 1 minute 31 seconds.**
That is the runtime of `exploratory_probes.py`, and nothing else. It is *not* a
record of a 20-minute exploratory session, and it must not be presented as one.

The charter above specifies a 20-minute time box. **That time box was not
observed as a continuous, personally-conducted session.** The exploration was
carried out as part of this automated work session: the page was read, the oracles
chosen, the behaviour probed interactively, and each resulting observation then
written up as an explicit re-runnable check. No stopwatch bounded it and no
minute-by-minute split (setup / testing / note-writing) was measured, so no such
split is reported here — inventing one would be exactly the kind of fabricated
record this submission avoids elsewhere.

**What this means for the submission.** The *findings* below are real, reproducible
and independently verifiable by running the script. The *session discipline* that
Day 23 teaches — an uninterrupted human time box, with notes taken as they occur —
is not demonstrated by this artefact. To claim that properly, re-run the charter by
hand against the same page for a timed 20 minutes and keep your own notes; this
file then stands as the verification pass over what you found.

## Observations

Classification: **Defect** (contradicts an oracle) / **Question** (needs a spec
decision) / **Note** (worth recording, not a fault).

| # | Class | Observation |
|---|---|---|
| OBS-1 | Defect | **Apply and Proceed to payment are inert.** `document.scripts.length` is 0 and neither button has an `onclick` or sits in a `<form>`. Nothing on the page responds to activation. |
| OBS-2 | Defect | **The applied-coupon message is static text, not state.** Replacing `SAVE10` with `TOTALLY-INVALID-CODE` and pressing Apply leaves the confirmation reading "Coupon SAVE10 applied" and every total unchanged. The page asserts a fact about the order that it is not tracking. |
| OBS-3 | Defect | **An applied coupon cannot be removed.** No remove, clear or undo control exists and the field is pre-populated. A customer who applied the wrong code has no route back. |
| OBS-4 | Note | **The arithmetic is correct.** 1,000 − 100 + 50 = 950, and the page shows 950. The charter's overpayment question cannot be answered here, because no refund path exists to disagree with it. |
| OBS-5 | Question | **Enter in the coupon field does nothing.** The input is not in a form, so Enter submits nothing and gives no feedback. Whether that is acceptable is a spec decision, so it is raised as a question rather than filed. |
| OBS-6 | Note | **Currency is `Rs` and the discount uses U+2212 MINUS SIGN.** Neither is wrong; both are worth pinning in a spec, since U+2212 is announced differently by some screen readers and `Rs` is not an ISO currency code. |
| OBS-7 | Note | **Cross-check of DEF-OSS-0142 at desktop width.** Control heights at 1280 px are 36 px (coupon), 36 px (Apply) and 43 px (Proceed to payment) — all below the 44 px minimum, confirming the finding is not narrow-viewport-only. |

## What OBS-2 would have meant for EXP-OSS-007

OBS-2 is the same *class* of fault EXP-OSS-007 was written to hunt: a figure shown
to the customer that is decoupled from the state the system actually holds. On this
static page it is cosmetic. On a real checkout, a confirmation that does not track
the coupon it names is precisely how a refund gets calculated from the wrong total.
That is the argument for running EXP-OSS-007 against a real build as soon as one
exists.

## Files

| File | What it is |
|---|---|
| `exploratory_probes.py` | The probes; re-runnable, takes the page path as its argument |
| `observations.json` | Raw evidence for every observation, with timestamps |
| `session-timing.txt` | Machine-recorded session start and end |
| `day23-session-page.png` | The page as it stood during the session |
