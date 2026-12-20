<!-- singularity-flow:record-document sha256:eea2e6d68e5be0ea257cddde70a6d7500065322236cb592da3c6f5724f6320aa -->
# Release verification evidence index — evaluation-groups-2

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-60eefab0b8d70ee8e38f (implementation) | `context/code-delivery/tests/attempts/implementation/TA-60eefab0b8d70ee8e38f.json` | `f0a6d5b389fea7b05721bc42ae4a3ca0bf2ea7367e98f09e1730fb0cbc0240c4` |

## Observed results

- `.-maven-tests` (implementation): passed, 12 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: Not run: SFlow's limit for Java: its generated check cannot call RuleEvaluator.evaluateGrouped as declared (takes other arguments); this is not your code.

## Gaps

- Bug stress test failed; went on: 1 planted bug survived on changed lines.
- Independent check not run: Not run: SFlow's limit for Java: its generated check cannot call RuleEvaluator.evaluateGrouped as declared (takes other arguments); this is not your code.
- Edge cases and assertions ran in part: 10 changed edge cases have no matching test (nullability-guard in validateGroupedCondition at src/main/java/com/ruleengine/engine/RuleEvaluator.java:154; nullability-guard in validateGroupedCondition at src/main/java/com/ruleengine/engine/RuleEvaluator.java:163; nullability-guard in validateGroupedCondition at src/main/java/com/ruleengine/engine/RuleEvaluator.java:170; and 7 more).
- Property checks ran in part: Build & review completed only part of the check after 1 repair (No property test or reason for evaluateAdHoc (src/main/java/com/ruleengine/service/RuleService.java:40): add one, or @property-none: <reason> above it).
- Independent check not run: Specification still gave it no input it can run after 1 repair (No rule listed under ## Executable rules can run as the independent check: EVALUATION-GROUPS-2:REQ-001's Rule: is not one SFlow can compute (Ambiguous: states an input condition but no checkable result); EVALUATION-GROUPS-2:REQ-002's Rule: is not one SFlow can compute (Ambiguous: states an input condition but no checkable result)).
