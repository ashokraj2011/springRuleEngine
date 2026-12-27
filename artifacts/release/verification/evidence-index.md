<!-- singularity-flow:record-document sha256:dc899d568c94d3a60f886fea75ec57871f53d8800ae531902078433828eb27d6 -->
# Release verification evidence index — dec-27

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-d9ad0206b2db9804a687 (implementation) | `context/code-delivery/tests/attempts/implementation/TA-d9ad0206b2db9804a687.json` | `d2b5f0adc2ed18a129ff4e993f23424c19ac7eeecf2728ecae9886b88942db4e` |

## Observed results

- `.-maven-tests` (implementation): passed, 19 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.

## Gaps

- Independent check not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Edge cases and assertions ran in part: 32 changed edge cases have no matching test (boundary-condition in hasUnbalancedBrackets at src/main/java/com/ruleengine/engine/FieldResolver.java:151; nullability-guard in evaluate at src/main/java/com/ruleengine/engine/RuleEvaluator.java:70; nullability-guard in evaluate at src/main/java/com/ruleengine/engine/RuleEvaluator.java:92; and 29 more).
- Property checks ran in part: Build & review completed only part of the check after 2 repairs (No property test or reason for setField (src/main/java/com/ruleengine/model/ConditionNode.java:111): add one, or @property-none: <reason> above it).
- Independent code review not run: Independent review skipped with 0 of 0 packets received. No review credit.
- Independent check not run: Specification still gave it no input it can run after 1 repair (No rule listed under ## Executable rules can run as the independent check: DEC-27:REQ-001's Rule: is not one SFlow can compute (Ambiguous: states an input condition but no checkable result); DEC-27:REQ-002's Rule: is not one SFlow can compute (Ambiguous: states an input condition but no checkable result); DEC-27:REQ-003 states no `Rule:` and no example table).
