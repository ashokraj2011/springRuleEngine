<!-- singularity-flow:record-document sha256:9ab38779d36fce23b612672de5309a919f8c9a5197f5c02906de3ea92d180107 -->
# Release verification evidence index — after-fix-2

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-981000d7546ba33606d8 (implementation) | `context/code-delivery/tests/attempts/implementation/TA-981000d7546ba33606d8.json` | `1005067320fb80347773c0c887358d25ed89026f3f808315daf2e3445c2d5232` |

## Observed results

- `.-maven-tests` (implementation): passed, 11 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: The approved plan and specification need a supported holdout interface and executable rules.

## Gaps

- Independent check not run: The approved plan and specification need a supported holdout interface and executable rules.
- Property checks ran in part: Build & review gave it no input it can run after its repairs (4 planned correctness properties have no passing non-hollow property test yet: P2 (AFTER-FIX-2:REQ-002: example-only — The single result equals the exact sum divided by the count using DECIMAL128.); P3 (AFTER-FIX-2:REQ-003: example-only — The result contains every value with maximum numeric frequency and no other values.); P4 (AFTER-FIX-2:REQ-004: example-only — The result is the middle value for odd counts and the DECIMAL128 average of the middle pair for even counts.)).
- Independent check not run: Specification gave it no input it can run after its repairs (No rule a check can compute was found, so the independent check will not run).
- Independent check not run: Planning gave it no input it can run after its repairs (The sflow-holdout block cannot run: the approved Specification states no `Rule:` the check could run).
