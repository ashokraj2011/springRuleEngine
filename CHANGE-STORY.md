<!-- singularity-flow:change-story {"summary":"4 files and 5 functions changed, 7 tests; SFlow's run: 12 passed. Flagged: 2 failures approved hands-free.","steps":["implementation@1"]} -->
# What this change does: dec-16, "evaluation groups 7"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-15 23:03 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Bug stress test found a planted bug that survived after 2 repairs; approved hands-free with this flagged: src/main/java/com/ruleengine/engine/RuleEvaluator.java:84 (Flip arithmetic operator '-' to '+').
- Build & review version 1: Independent review reported 1 finding(s). Inspect the review before continuing.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .

Requirements:

- `DEC-16:REQ-001` The evaluator accepts the scoped named-field grammar for `balance > 100 AND status = active` and applies both comparisons to each ordered tuple independently. *(S1)* For any: customerId, numeric balance, and status values from one input row Rule: rowMatches(customerId, balance, status) == (balance > 100 AND status == active)
- `DEC-16:REQ-002` The evaluator returns one result for every input tuple in original order, distinguishing matching and non-matching rows. *(S2)*
- `DEC-16:REQ-003` The evaluator explicitly rejects malformed rules and tuples with missing, null, or non-numeric required values; such input is not a match. *(S3)*
- `DEC-16:REQ-004` An empty valid tuple collection produces an empty result collection. *(S4)*

Acceptance criteria:

- `DEC-16:AC-001` Maven tests pass and functional tests exercise the supported rule grammar and row-wise evaluation for the example rule. *(S1)* [scope:SRI-e2761826092c]

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `DEC-16:AC-001`, `DEC-16:REQ-001`, `DEC-16:REQ-002`, `DEC-16:REQ-003`, `DEC-16:REQ-004`)

- **Edited** `RuleEvaluator.evaluate`: not described yet. Also adds a small helper, `RuleEvaluator.evaluateRows`, used only here.
- **New** `RuleEvaluator.evaluateSingle`: not described yet.
- **New** `RuleEvaluator.validateRows`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/EvaluationRequest.java` (serves `DEC-16:AC-001`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/model/EvaluationResponse.java`

- **New** `EvaluationResponse.EvaluationResponse`: not described yet.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `DEC-16:AC-001`)

- **Edited** `RuleService.evaluateAdHoc`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `DEC-16:AC-001`)

- New test "evaluatesOrderedAccountRows", covers `DEC-16:AC-001`
- New test "rejectsInvalidAccountRows", covers `DEC-16:AC-001`
- New test "returnsEmptyRowsForEmptyAccountCollection", covers `DEC-16:AC-001`
- New test "seededRowsSatisfyBothPredicates"
- New test "seededRowsPreserveInputOrderAndCount"
- New test "seededInvalidRowsAreRejected"
- New test "seededEmptyRowsRemainEmpty"

SFlow ran them on the delivered code (Build & review version 1): 12 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 0 of 4 planned properties; SFlow did not run the check that the test can fail for 4: P1 (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).); P2 (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).); P3 (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) and 1 more. That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "seededRowsSatisfyBothPredicates" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:159`) · deterministic-loop · covers `DEC-16:REQ-001`
- Property test "seededRowsPreserveInputOrderAndCount" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:173`) · deterministic-loop · covers `DEC-16:REQ-002`
- Property test "seededInvalidRowsAreRejected" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:192`) · deterministic-loop · covers `DEC-16:REQ-003`
- Property test "seededEmptyRowsRemainEmpty" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:208`) · deterministic-loop · covers `DEC-16:REQ-004`
- Planned property `P1` (`DEC-16:REQ-001`): not run, SFlow's limit (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:159`) — Every row matches exactly when balance > 100 and status == active.
- Planned property `P2` (`DEC-16:REQ-002`): not run, SFlow's limit (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:173`) — Result row count equals input row count and each result retains its input position.
- Planned property `P3` (`DEC-16:REQ-003`): not run, SFlow's limit (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:192`) — Invalid rule or row input is rejected rather than represented as a successful match.
- Planned property `P4` (`DEC-16:REQ-004`): not run, SFlow's limit (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:208`) — The returned row-results collection is empty.

### Bugs caught during mutation testing

Build & review version 1: 3/4 valid synthetic bugs caught, 1 uncaught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:62` — Negate Java guard 'if (safeData.containsKey("accounts"))' (caught by `RuleEngineApiTest.seededEmptyRowsRemainEmpty`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:63` — Return null instead of 'evaluateRows(rule, safeData, includeTrace)' (caught by `RuleEngineApiTest.seededEmptyRowsRemainEmpty`)
- Caught `M-007` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:65` — Return null instead of 'evaluateSingle(rule, safeData, includeTrace)' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Uncaught `M-002` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:84` — Flip arithmetic operator '-' to '+'

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: the approved rule for DEC-16:REQ-001 uses `customerId`, which is not one of its inputs. This is the approved rule's shape, not the code; the code step's own tests check it.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: the approved rule for DEC-16:REQ-001 uses `customerId`, which is not one of its inputs. This is the approved rule's shape, not the code; the code step's own tests check it.
- Build & review version 1: Bug stress-test survivor (M-002) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:84: Flip arithmetic operator '-' to '+'
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
