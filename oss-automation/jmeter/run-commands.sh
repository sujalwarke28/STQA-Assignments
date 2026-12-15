#!/bin/bash
# STQA Day 21 - JMeter run commands
# TARGET MUST BE LOCAL OR EXPLICITLY AUTHORISED. Never a public site.

PLAN=jmeter/oss-checkout-performance.jmx

# 1. Validation run - 1 user, 1 loop. Confirms the plan is correct
#    BEFORE anything is measured.
jmeter -n -t $PLAN -Jthreads=1 -Jrampup=1 -Jloops=1 \
       -l results/validation.jtl -e -o reports/validation-html

# 2. Warm-up - results discarded (caches, JIT, connection pools)
jmeter -n -t $PLAN -Jthreads=5 -Jrampup=5 -Jloops=5 \
       -l results/warmup.jtl

# 3. Measured workload - 50 users over 50s, 20 loops = 1000 requests
jmeter -n -t $PLAN -Jthreads=50 -Jrampup=50 -Jloops=20 \
       -l results/workload.jtl -e -o reports/workload-html

# -n  non-GUI. The GUI must NEVER be used for a measured run.
# -J  sets a property read by ${__P(...)} in the plan, so the same
#     saved file serves every run without being edited.
