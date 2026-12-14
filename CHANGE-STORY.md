<!-- singularity-flow:change-story {"summary":"4 files and 7 functions changed, 6 tests; SFlow's run: 11 passed. Flagged: 2 failures approved hands-free.","steps":["implementation@1"]} -->
# What this change does: evaluation-groups-5, "evaluation groups 5"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-14 00:03 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Review this change against the approved behavior. Use a data parser for supplied values.
- Build & review version 1: Independent review skipped with 0 of 0 packets received. No review credit.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .

Requirements:

- `EVALUATION-GROUPS-5:REQ-001` Each account tuple is evaluated independently. A row matches only when its balance is greater than 100 and its status is active. *(S1)* For any: number balance, string status Rule: balance > 100 && status == "active"
- `EVALUATION-GROUPS-5:REQ-002` Evaluation returns exactly one Boolean result per input tuple in input order; an empty input collection returns no results. *(S2)*
- `EVALUATION-GROUPS-5:REQ-003` The Maven functional tests exercise the account evaluation using the existing JSON RuleDefinition/ConditionNode rule structure and verify the row-wise results. [scope:SRI-e2761826092c] *(S1)*

Acceptance criteria:

- `EVALUATION-GROUPS-5:AC-001` The Maven test suite passes and includes a functional test using the rule structure to verify true for a row with balance greater than 100 and active status, and false when either condition is not met. *(S1)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/RuleController.java` (serves `EVALUATION-GROUPS-5:AC-001`, `EVALUATION-GROUPS-5:REQ-002`)

- **New** `RuleController.evaluateGroup`: not described yet.

**New** `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` (serves `EVALUATION-GROUPS-5:AC-001`, `EVALUATION-GROUPS-5:REQ-002`)

- **New** `GroupEvaluationRequest.GroupEvaluationRequest`: not described yet.
- **New** `GroupEvaluationRequest.getRule`: not described yet.
- **New** `GroupEvaluationRequest.setRule`: not described yet.
- **New** `GroupEvaluationRequest.getRows`: not described yet.
- **New** `GroupEvaluationRequest.setRows`: not described yet.

**New** `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` (serves `EVALUATION-GROUPS-5:AC-001`, `EVALUATION-GROUPS-5:REQ-002`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `EVALUATION-GROUPS-5:REQ-001`, `EVALUATION-GROUPS-5:REQ-002`)

- **New** `RuleService.evaluateGroup`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `EVALUATION-GROUPS-5:AC-001`)

- New test "groupEvaluationReturnsMatchesInInputOrder", covers `EVALUATION-GROUPS-5:AC-001`
- New test "groupEvaluationAcceptsEmptyRows", covers `EVALUATION-GROUPS-5:AC-001`
- New test "groupEvaluationRejectsInvalidRuleEvenWithEmptyRows", covers `EVALUATION-GROUPS-5:AC-001`
- New test "seededRowsMatchTheAccountPredicate"
- New test "seededRowCollectionsPreserveResultCardinalityAndOrder"
- New test "groupEvaluationDoesNotRequestTraces"

SFlow ran them on the delivered code (Build & review version 1): 11 passed.

### Property-based tests

Build & review version 1: 1/2 planned properties verified. Not proven: P1 (its property test 'seededRowsMatchTheAccountPredicate' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 2 challenge(s) (planted bugs and/or pre-Story code) without failing)).

- Property test "seededRowsMatchTheAccountPredicate" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:162`) · deterministic-loop · 200 cases · covers `EVALUATION-GROUPS-5:REQ-001`
- Property test "seededRowCollectionsPreserveResultCardinalityAndOrder" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:188`) · deterministic-loop · 200 cases · covers `EVALUATION-GROUPS-5:REQ-002`
- Planned property `P1` (`EVALUATION-GROUPS-5:REQ-001`): not proven: its property test 'seededRowsMatchTheAccountPredicate' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 2 challenge(s) (planted bugs and/or pre-Story code) without failing) via deterministic-loop (200 cases) (`src/test/java/com/ruleengine/RuleEngineApiTest.java:162`) — invariant: response.matched equals (balance > 100) AND (status == "active").
- Planned property `P2` (`EVALUATION-GROUPS-5:REQ-002`): verified via deterministic-loop (200 cases) (`src/test/java/com/ruleengine/RuleEngineApiTest.java:188`) — invariant: results.size() == rows.size() and each results[i] equals the match for rows[i].

### Bugs caught during mutation testing

Build & review version 1: 6/6 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java:24` — Return null instead of 'rule' (caught by `RuleEngineApiTest.groupEvaluationDoesNotRequestTraces`)
- Caught `M-002` at `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java:32` — Return null instead of 'rows' (caught by `RuleEngineApiTest.groupEvaluationDoesNotRequestTraces`)
- Caught `M-003` at `src/main/java/com/ruleengine/api/RuleController.java:33` — Return null instead of 'service.evaluateGroup(request)' (caught by `RuleEngineApiTest.groupEvaluationAcceptsEmptyRows`)
- Caught `M-004` at `src/main/java/com/ruleengine/service/RuleService.java:51` — Negate Java guard 'if (!validation.valid())' (caught by `RuleEngineApiTest.groupEvaluationDoesNotRequestTraces`)
- Caught `M-005` at `src/main/java/com/ruleengine/service/RuleService.java:56` — Flip boolean 'false' to 'true' (caught by `RuleEngineApiTest.groupEvaluationDoesNotRequestTraces`)
- Caught `M-006` at `src/main/java/com/ruleengine/service/RuleService.java:58` — Return null instead of 'new GroupEvaluationResponse(results)' (caught by `RuleEngineApiTest.groupEvaluationDoesNotRequestTraces`)

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: the approved rule for EVALUATION-GROUPS-5:REQ-001 uses `status`, which is not one of its inputs. This is the approved rule's shape, not the code; the code step's own tests check it.

## Flags to review

- Build & review version 1: Property P1 for EVALUATION-GROUPS-5:REQ-001 is hollow: Cannot fail — Property test passed against all 2 challenge(s) (planted bugs and/or pre-Story code) without failing..
- Build & review version 1: The independent check from the approved Specification did not run: the approved rule for EVALUATION-GROUPS-5:REQ-001 uses `status`, which is not one of its inputs. This is the approved rule's shape, not the code; the code step's own tests check it.
- Build & review version 1: Planned property P1 (EVALUATION-GROUPS-5:REQ-001) is hollow: invariant: response.matched equals (balance > 100) AND (status == "active").
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
- Build & review version 1: No independent source-grounded review report exists.
