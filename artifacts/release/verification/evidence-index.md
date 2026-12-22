<!-- singularity-flow:record-document sha256:7c04e7dd23d6bad7a248ef197429c69037fff52708a9d3cbf4ff5013181d42f2 -->
# Release verification evidence index — yxz

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-64a753919a0b6006a25f (implementation) | `context/code-delivery/tests/attempts/implementation/TA-64a753919a0b6006a25f.json` | `564793f40f5b9459597c033a6bdaf1f109085a47f3a63c52e7eb398aa02b4417` |

## Observed results

- `.-maven-tests` (implementation): passed, 13 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.

## Gaps

- `YXZ:AC-002` reads missing.
- `YXZ:AC-003` reads missing.
- Bug stress test failed (one repair tried); went on under warn: 2 planted bugs survived on changed lines.
- Property checks failed for YXZ:REQ-003, YXZ:REQ-004, YXZ:REQ-005; went on: 1/4 planned properties verified. Not proven: P2 (its property test 'p2ResultCardinalityMatchesDistinctKeys' completed 8 of 20 required checks); P3 (its property test 'p3InvalidKeysAreAlwaysRejected' completed 2 of 20 required checks); P4 (its property test 'p4StrictGreaterThanHoldsAroundThreshold' completed 3 of 20 required checks).
- Independent check not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Edge cases and assertions ran in part: 13 changed edge cases have no matching test (nullability-guard in evaluateLeafNode at src/main/java/com/ruleengine/engine/RuleEvaluator.java:256; nullability-guard in collectGroupedNamespaces at src/main/java/com/ruleengine/engine/RuleEvaluator.java:283; nullability-guard in collectGroupedNamespaces at src/main/java/com/ruleengine/engine/RuleEvaluator.java:287; and 10 more).
