<!-- singularity-flow:change-story {"summary":"7 files and 14 functions changed, 7 tests; SFlow's run: 12 passed. Flagged: 2 failures approved hands-free.","steps":["implementation@1"]} -->
# What this change does: evaluation-groups-2, "evaluation groups"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-20 05:19 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Bug stress test found a planted bug that survived for EVALUATION-GROUPS-2:REQ-003 after 1 repair; approved hands-free with this flagged: src/main/java/com/ruleengine/engine/RuleEvaluator.java:100 (Flip logical operator '||' to '&&').
- Build & review version 1: Independent review reported 1 finding(s). Inspect the review before continuing.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity

Requirements:

- `EVALUATION-GROUPS-2:REQ-001` Evaluation accepts a namespace/entity JSON array and explicitly configured grouping keys, evaluates each row/group against the rule, and returns a boolean result while retaining the grouping-key values as metadata. *(S1)* For any: valid input row with all configured grouping keys and referenced fields present and correctly typed Rule: result.metadata contains each configured grouping-key value and
- `EVALUATION-GROUPS-2:REQ-002` The evaluation contract preserves the input row order and produces deterministic results for the same input, grouping configuration, and rule. *(S1)* For any: two evaluations with identical valid input, configuration, and rule Rule: their ordered result arrays are equal and result[i] corresponds to input row i
- `EVALUATION-GROUPS-2:REQ-003` Evaluation rejects malformed JSON, missing grouping keys or referenced fields, and wrong field types with a clear validation error; a valid empty input array returns an empty result. *(S2)*

Acceptance criteria:

- `EVALUATION-GROUPS-2:AC-001` Maven tests and functional tests exercise the supported rule grammar and the observable grouped-evaluation outcomes, including valid, empty, and invalid-input cases. *(S1, S2)* [scope:SRI-e2761826092c]

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` (serves `EVALUATION-GROUPS-2:REQ-003`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `EVALUATION-GROUPS-2:REQ-001`, `EVALUATION-GROUPS-2:REQ-002`, `EVALUATION-GROUPS-2:REQ-003`)

- **New** `RuleEvaluator.evaluateGrouped`: not described yet.
- **New** `RuleEvaluator.validateGroupedCondition`: not described yet.
- **New** `RuleEvaluator.validateGroupedRow`: not described yet.
- **New** `RuleEvaluator.validateGroupedField`: not described yet.
- **New** `RuleEvaluator.validateGroupedFieldCompatibility`: not described yet.
- **New** `RuleEvaluator.sameGroupedValueType`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleValidator.java` (serves `EVALUATION-GROUPS-2:REQ-003`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/model/EvaluationRequest.java`

- **Edited** `EvaluationRequest.EvaluationRequest`: not described yet.
- **Edited** `EvaluationRequest.getData`: not described yet.
- **Edited** `EvaluationRequest.setData`: not described yet.
- **New** `EvaluationRequest.getGroupingKeys`: not described yet.
- **New** `EvaluationRequest.setGroupingKeys`: not described yet.
- **New** `EvaluationRequest.isGrouped`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/EvaluationResponse.java`

- **New** `EvaluationResponse.EvaluationResponse`: not described yet.

**New** `src/main/java/com/ruleengine/model/GroupedEvaluationResult.java`

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java`

- **Edited** `RuleService.evaluateAdHoc`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `EVALUATION-GROUPS-2:AC-001`)

- New test "groupedEvaluationPreservesMetadataOrderAndGrammarResults", covers `EVALUATION-GROUPS-2:AC-001`
- New test "groupedEvaluationReturnsEmptyForEmptyArray"
- New test "groupedEvaluationRejectsMissingKeyAndWrongType"
- New test "groupedEvaluationRejectsWrongTypeWhenGroupingKeyIsPresent"
- New test "groupedEvaluationPropertyChecksUseSeededInputs"
- New test "groupedEvaluationPropertyChecksStableOrder"
- New test "groupedEvaluationPropertyChecksInvalidInputRejectionShape"

SFlow ran them on the delivered code (Build & review version 1): 12 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 0 of 3 planned properties; SFlow did not run the check that the test can fail for 3: P1 (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).); P2 (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).); P3 (SFlow could not run this check). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "groupedEvaluationPropertyChecksInvalidInputRejectionShape" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:199`) · deterministic-loop · covers `EVALUATION-GROUPS-2:REQ-003`
- Property test "groupedEvaluationPropertyChecksUseSeededInputs" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:169`) · deterministic-loop · covers `EVALUATION-GROUPS-2:REQ-001`
- Property test "groupedEvaluationPropertyChecksStableOrder" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:185`) · deterministic-loop · covers `EVALUATION-GROUPS-2:REQ-002`
- Planned property `P1` (`EVALUATION-GROUPS-2:REQ-001`): not run, SFlow's limit (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:169`) — Each output row contains the configured key metadata, and its boolean equals the conjunction of the supported comparisons for the corresponding input row.
- Planned property `P2` (`EVALUATION-GROUPS-2:REQ-002`): not run, SFlow's limit (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:185`) — Output index `i` corresponds to input index `i`, and repeated evaluations return equal ordered results.
- Planned property `P3` (`EVALUATION-GROUPS-2:REQ-003`): not run, SFlow's limit (SFlow could not run this check) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:199`) — Invalid grouped input is rejected without a success result; a valid empty array returns an empty result.

### Bugs caught during mutation testing

Build & review version 1: 5/7 valid synthetic bugs caught, 1 uncaught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:100` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.groupedEvaluationPropertyChecksUseSeededInputs`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:154` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.groupedEvaluationPropertyChecksUseSeededInputs`)
- Caught `M-004` at `src/main/java/com/ruleengine/model/EvaluationRequest.java:49` — Return null instead of 'groupingKeys' (caught by `RuleEngineApiTest.groupedEvaluationPreservesMetadataOrderAndGrammarResults`)
- Caught `M-005` at `src/main/java/com/ruleengine/model/EvaluationRequest.java:58` — Invert equality '!=' to '==' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-006` at `src/main/java/com/ruleengine/service/RuleService.java:41` — Negate Java guard 'if (request.isGrouped())' (caught by `RuleEngineApiTest.groupedEvaluationPreservesMetadataOrderAndGrammarResults`)
- Uncaught `M-007` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:100` — Flip logical operator '||' to '&&'

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: Not run: SFlow's limit for Java: its generated check cannot call RuleEvaluator.evaluateGrouped as declared (takes other arguments); this is not your code.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: Not run: SFlow's limit for Java: its generated check cannot call RuleEvaluator.evaluateGrouped as declared (takes other arguments); this is not your code.
- Build & review version 1: Bug stress-test survivor (M-007) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:100: Flip logical operator '||' to '&&'
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
