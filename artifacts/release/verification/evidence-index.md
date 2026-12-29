<!-- singularity-flow:record-document sha256:ef2f93dfd5490369a78119579e5829663cc7c07b3e77d2c6f53e61ed6dfc6987 -->
# Release verification evidence index — pre-filter

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-7b0160449d80645e0a9d (implementation) | `context/code-delivery/tests/attempts/implementation/TA-7b0160449d80645e0a9d.json` | `ae0f3f38f394fb33a1963c71f4c4d9d4fabbff037631b187c79447697c5e226f` |

## Observed results

- `maven-tests` (implementation): passed, 16 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: The approved plan and specification need a supported holdout interface and executable rules. The rule for PRE-FILTER:REQ-004 cannot run as an independent check: it calls rejected, which the sflow-holdout block does not name.

## Gaps

- Edge cases and assertions ran in part: SFlow can't tell whether a test covers 7 changed edge cases: no changed test calls comparator; resolve by name.
- Independent check not run: Build & review still gave it no input it can run after 1 repair (The approved independent holdout could not be verified for implementation).
- Property checks ran in part: Build & review verified 1 planned property, but left uncovered functions after 1 repair (No property test or reason for evaluateAdHoc (src/main/java/com/ruleengine/service/RuleService.java:41): add one, or @property-none: <reason> above it).
- Independent check not run: Planning still gave it no input it can run after 1 repair (The sflow-holdout block cannot run: The rule for PRE-FILTER:REQ-004 cannot run as an independent check: it calls rejected, which the sflow-holdout block does not name).
