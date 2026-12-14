<!-- singularity-flow:record-document sha256:466c61c5a4c8eb7f8fe4301b25f7a0768e6274d2d63521c72ad2616f9724ae70 -->
# Release verification evidence index — ashok-101

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-eeb8178e97a0778325b6 (implementation) | `context/code-delivery/tests/attempts/implementation/TA-eeb8178e97a0778325b6.json` | `6b430ba9fca7df599d7b17cf8b87e8fb90c47f0ddca9be1802681efa144810b9` |

## Observed results

- `.-maven-tests` (implementation): passed, 13 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: the approved rule for ASHOK-101:REQ-003 is not one expression SFlow can read: `match(row) = (row.balance > 100 AND row.status = 'active')`. This is the approved rule's shape, not the code; the code step's own tests check it.

## Gaps

- Bug stress test failed; went on: 2 planted bugs survived on changed lines.
- Property checks ran in part: no property test or reason for evaluateGroups (src/main/java/com/ruleengine/api/RuleController.java:32), evaluateGrouped (src/main/java/com/ruleengine/service/RuleService.java:51).
- Independent check not run: the approved rule for ASHOK-101:REQ-003 is not one expression SFlow can read: `match(row) = (row.balance > 100 AND row.status = 'active')`. This is the approved rule's shape, not the code; the code step's own tests check it.
- Edge cases and assertions ran in part: 15 changed edge cases have no matching test (nullability-guard in evaluate at src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java:34; error-path in evaluate at src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java:35; error-path in parseComparison at src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:78; and 12 more).
- Independent code review not run: Independent review skipped with 0 of 1 packets received. No review credit.
- Independent check not run: Specification still gave it no input it can run after 1 repair (The rule for ASHOK-101:REQ-003 is not one expression SFlow can read: `match(row) = (row.balance > 100 AND row.status = 'active')`, so the independent check cannot run it in Java).
