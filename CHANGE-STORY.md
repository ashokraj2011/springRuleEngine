<!-- singularity-flow:change-story {"summary":"5 files and 10 functions changed, 4 tests; SFlow's run: 9 passed. Flagged: 1 failure approved hands-free.","steps":["implementation@1"]} -->
# What this change does: eval-ccre, "evaluation groups (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-13 15:58 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Received 1 of 1 review packets. Reviewer identity is unverified. No independent review credit.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .

Requirements:

- `EVAL-CCRE:REQ-001` An evaluation group MUST evaluate each input row independently. A row matches only when every condition in the group is true for that same row; conditions from different rows MUST NOT be combined. *(S1)* For any: a row with balance `b` and status `s` Rule: rowMatches == (b > 100 AND s == "active")
- `EVAL-CCRE:REQ-002` The evaluation input MUST support account-attribute tuples containing balance and status, and evaluation MUST produce a corresponding match result for every input row. *(S1)* For any: an input collection with `n` rows Rule: numberOfResults == n
- `EVAL-CCRE:REQ-003` The rule grammar MUST support the confirmed example `balance > 100 AND status = active`, with the comparison and conjunction applied to each row as specified above. The rule grammar MUST be covered by Maven tests and functional tests. [scope:SRI-e2761826092c] *(S1)*

Acceptance criteria:

- `EVAL-CCRE:AC-001` Maven tests and functional tests MUST exercise the example rule grammar and verify row-wise results, including a row that satisfies both conditions and a row that does not. *(S1)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/RuleController.java`

- **New** `RuleController.evaluateRows`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `EVAL-CCRE:REQ-001`, `EVAL-CCRE:REQ-002`)

- **New** `RuleEvaluator.evaluateRows`: not described yet.

**New** `src/main/java/com/ruleengine/model/RowEvaluationRequest.java` (serves `EVAL-CCRE:REQ-002`)

- **New** `RowEvaluationRequest.RowEvaluationRequest`: not described yet.
- **New** `RowEvaluationRequest.getRule`: not described yet.
- **New** `RowEvaluationRequest.setRule`: not described yet.
- **New** `RowEvaluationRequest.getRows`: not described yet.
- **New** `RowEvaluationRequest.setRows`: not described yet.
- **New** `RowEvaluationRequest.isIncludeTrace`: not described yet.
- **New** `RowEvaluationRequest.setIncludeTrace`: not described yet.

**New** `src/main/java/com/ruleengine/model/RowEvaluationResponse.java` (serves `EVAL-CCRE:REQ-002`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java`

- **New** `RuleService.evaluateRows`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `EVAL-CCRE:AC-001`)

- New test "evaluatesEachRowIndependentlyAndPreservesInputOrder"
- New test "rowResultsMatchIndependentEvaluationsForSeededInputs"
- New test "rowResultsPreserveCardinalityAndPositionForSeededInputs"
- New test "exampleGrammarMatchesOnlyRowsSatisfyingBothPredicatesForSeededInputs"

SFlow ran them on the delivered code (Build & review version 1): 9 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 0 of 3 planned properties; SFlow did not run the check that the test can fail for 3: P1 (The test ran but its completed checks were not measured.); P2 (The test ran but its completed checks were not measured.); P3 (The test ran but its completed checks were not measured.). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "rowResultsMatchIndependentEvaluationsForSeededInputs" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:149`) · deterministic-loop · covers `EVAL-CCRE:REQ-001`
- Property test "rowResultsPreserveCardinalityAndPositionForSeededInputs" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:175`) · deterministic-loop · covers `EVAL-CCRE:REQ-002`
- Property test "exampleGrammarMatchesOnlyRowsSatisfyingBothPredicatesForSeededInputs" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:196`) · deterministic-loop · covers `EVAL-CCRE:REQ-003`
- Planned property `P1` (`EVAL-CCRE:REQ-001`): not run, SFlow's limit (The test ran but its completed checks were not measured.) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:149`) — Each result matches evaluating that same rule against only the row at the corresponding input position; reordering input rows reorders results without changing per-row match values.
- Planned property `P2` (`EVAL-CCRE:REQ-002`): not run, SFlow's limit (The test ran but its completed checks were not measured.) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:175`) — The number of results equals the number of input rows, including zero rows, and result positions correspond to input positions.
- Planned property `P3` (`EVAL-CCRE:REQ-003`): not run, SFlow's limit (The test ran but its completed checks were not measured.) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:196`) — Each output match is true exactly when both approved example predicates evaluate true on its corresponding row.

### Bugs caught during mutation testing

Build & review version 1: 5/8 valid synthetic bugs caught, 2 uncaught. Ran in part: The stress test finished 7 of 8 planted bugs (5 caught; 1 sat on lines no test reached), so it is not passed. Way on: run it again (the planted bugs that finished are kept for the same code), or the approver weighs it on the code approval.

- Caught `M-001` at `src/main/java/com/ruleengine/model/RowEvaluationRequest.java:19` — Flip boolean 'true' to 'false' (caught by `RuleEngineApiTest.evaluatesEachRowIndependentlyAndPreservesInputOrder`)
- Caught `M-002` at `src/main/java/com/ruleengine/model/RowEvaluationRequest.java:25` — Return null instead of 'rule' (caught by `RuleEngineApiTest.evaluatesEachRowIndependentlyAndPreservesInputOrder`)
- Caught `M-003` at `src/main/java/com/ruleengine/model/RowEvaluationRequest.java:33` — Return null instead of 'rows' (caught by `RuleEngineApiTest.evaluatesEachRowIndependentlyAndPreservesInputOrder`)
- Caught `M-004` at `src/main/java/com/ruleengine/model/RowEvaluationRequest.java:41` — Return the opposite boolean instead of 'includeTrace' (caught by `RuleEngineApiTest.evaluatesEachRowIndependentlyAndPreservesInputOrder`)
- Caught `M-005` at `src/main/java/com/ruleengine/api/RuleController.java:34` — Return null instead of 'service.evaluateRows(request)' (caught by `RuleEngineApiTest.evaluatesEachRowIndependentlyAndPreservesInputOrder`)
- Uncaught `M-006` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:80` — [nearby] Flip boolean 'true' to 'false'
- Uncaught `M-007` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:74` — [nearby] Flip arithmetic operator '-' to '+'

## Flags to review

- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
- Build & review version 1: No independent source-grounded review report exists.
