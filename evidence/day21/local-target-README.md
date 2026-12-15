# Day 21 local performance target

A static stand-in for the OSS catalogue endpoint, served by Python's
built-in `http.server`. Day 21 must never be pointed at a public site,
so the measured run uses this instead.

    cd oss-automation/jmeter/local-target
    python3 -m http.server 8099

`GET /api/products` then returns the JSON in `api/products`.

IMPORTANT: port 8080 is deliberately NOT used - a Jenkins instance was
already listening on localhost:8080 on the run machine, and load-testing
an unrelated running service would be both wrong and meaningless.

LIMITATION: this serves a fixed file from memory/disk cache. It does no
database work, no coupon evaluation and no payment call, so the numbers
below measure the HTTP path and the harness, NOT application logic. They
establish the method, not a verdict on OSS checkout performance.
