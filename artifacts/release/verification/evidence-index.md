<!-- singularity-flow:record-document sha256:09bea66fa7305a36d05fa56f94d3a7c3fc043886f79c405e9ea4a63790f8a142 -->
# Release verification evidence index — dec-17-1

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-dea35d0445f2c3f44d7e (implementation) | `context/code-delivery/tests/attempts/implementation/TA-dea35d0445f2c3f44d7e.json` | `6b361049f669262019d82d8504135d3b654349ae47a4c0e5aa40dbac6dc44312` |

## Observed results

- `.-maven-tests` (implementation): passed, 13 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: the approved rule for DEC-17-1:REQ-002 needs distinct typed inputs and one comparison to an independent expected value. This is the approved rule's shape, not the code; the code step's own tests check it.

## Gaps

- Property checks ran in part: the property checks verified 0 of 3 planned properties; SFlow did not run the check that the test can fail for 3: P1 (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything); P2 (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything); P5 (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.
- Independent check not run: the approved rule for DEC-17-1:REQ-002 needs distinct typed inputs and one comparison to an independent expected value. This is the approved rule's shape, not the code; the code step's own tests check it.
- Edge cases and assertions ran in part: 18 changed edge cases have no matching test (error-path in evaluateGrouped at src/main/java/com/ruleengine/engine/RuleEvaluator.java:161; nullability-guard in evaluateGrouped at src/main/java/com/ruleengine/engine/RuleEvaluator.java:163; error-path in evaluateGrouped at src/main/java/com/ruleengine/engine/RuleEvaluator.java:164; and 15 more).
