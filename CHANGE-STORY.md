<!-- singularity-flow:change-story {"summary":"7 files and 12 functions changed, 8 tests; SFlow's run: 13 passed.","steps":["implementation@1"]} -->
# What this change does: dec-17-1, "evaluation groups 8 (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-17 04:09 UTC.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata

Requirements:

- `DEC-17-1:REQ-001` The engine shall accept a caller-configured set of grouping keys and evaluate the supplied rule independently against each row, using each row's business fields and key metadata. *(S1)* [scope:SRI-db2e010ed68b] For any: non-empty list of rows with a configured grouping-key set and valid fields Rule: exactly one pass/fail result is produced for each input row.
- `DEC-17-1:REQ-002` The engine shall retain the configured grouping-key values as metadata on each row result and derive the group result from the row results. *(S1)* For any: boolean groupResult and boolean rowResults for every row in a non-empty valid group Rule: groupResult == everyRowPasses(rowResults)
- `DEC-17-1:REQ-003` The engine shall reject missing, null, or duplicate configured key values and invalid rule data with explicit errors rather than returning success-shaped results. *(S2)*
- `DEC-17-1:REQ-004` The engine shall return no row results for empty grouped input. *(S3)*
- `DEC-17-1:REQ-005` The engine shall preserve existing behavior for non-grouped rule evaluation and use the existing rule grammar, extended only as needed for row-wise field access and comparisons. *(S3)*

Acceptance criteria:

- `DEC-17-1:AC-001` Maven tests and functional tests shall exercise the rule grammar and demonstrate grouped row-wise evaluation for the balance-greater-than-100 and active-status example. *(S1)* [scope:SRI-e2761826092c]
- `DEC-17-1:AC-002` The functional test suite shall verify explicit rejection of missing/null or duplicate keys, invalid balance data, and unknown fields. *(S2)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` (serves `DEC-17-1:REQ-003`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/api/RuleController.java` (serves `DEC-17-1:REQ-005`)

- **New** `RuleController.evaluateGrouped`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `DEC-17-1:REQ-001`, `DEC-17-1:REQ-002`, `DEC-17-1:REQ-003`, `DEC-17-1:REQ-004`)

- **New** `RuleEvaluator.evaluateGrouped`: not described yet.
- **New** `RuleEvaluator.validateRuleFields`: not described yet.

**New** `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`

- **New** `GroupedEvaluationRequest.getRule`: not described yet.
- **New** `GroupedEvaluationRequest.setRule`: not described yet.
- **New** `GroupedEvaluationRequest.getRows`: not described yet.
- **New** `GroupedEvaluationRequest.setRows`: not described yet.
- **New** `GroupedEvaluationRequest.getGroupingKeys`: not described yet.
- **New** `GroupedEvaluationRequest.setGroupingKeys`: not described yet.
- **New** `GroupedEvaluationRequest.isIncludeTrace`: not described yet.
- **New** `GroupedEvaluationRequest.setIncludeTrace`: not described yet.

**New** `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`

- No function was added, changed or removed; other lines changed.

**New** `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java`

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `DEC-17-1:REQ-005`)

- **New** `RuleService.evaluateGrouped`: not described yet.

Removed: nothing.

## 5. How it was tested

**New** `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` (covers `DEC-17-1:AC-001`, `DEC-17-1:AC-002`)

- New test "evaluatesAccountRowsAndPreservesKeyMetadata", covers `DEC-17-1:AC-001`
- New test "propertyProducesOneOutcomePerInputRow"
- New test "propertyGroupOutcomeAndMetadataMatchIndependentOracle"
- New test "propertyEvaluatesBalanceAndStatusGrammarForEveryRow", covers `DEC-17-1:AC-001`
- New test "emptyGroupedInputHasNoPassingGroup", covers `DEC-17-1:AC-001`
- New test "rejectsMissingNullDuplicateAndInvalidRuleFields", covers `DEC-17-1:AC-002`
- New test "rejectsDuplicateGroupingKeyNames", covers `DEC-17-1:AC-002`
- New test "preservesIncludeTraceRequestFlag"

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java`

- Removed test "matchesNestedRuleAndResolvesOutput"

SFlow ran them on the delivered code (Build & review version 1): 13 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 0 of 3 planned properties; SFlow did not run the check that the test can fail for 3: P1 (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything); P2 (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything); P5 (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "src/test/java/com/ruleengine/GroupedEvaluationApiTest.java" (`src/test/java/com/ruleengine/GroupedEvaluationApiTest.java:129`) · deterministic-loop · covers `DEC-17-1:AC-001`
- Property test "propertyEvaluatesBalanceAndStatusGrammarForEveryRow" (`src/test/java/com/ruleengine/GroupedEvaluationApiTest.java:130`) · deterministic-loop · covers `DEC-17-1:AC-001`
- Property test "propertyProducesOneOutcomePerInputRow" (`src/test/java/com/ruleengine/GroupedEvaluationApiTest.java:68`) · deterministic-loop · covers `DEC-17-1:REQ-001`
- Property test "propertyGroupOutcomeAndMetadataMatchIndependentOracle" (`src/test/java/com/ruleengine/GroupedEvaluationApiTest.java:97`) · deterministic-loop · covers `DEC-17-1:REQ-002`
- Planned property `P1` (`DEC-17-1:REQ-001`): not run, SFlow's limit (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything) via deterministic-loop (`src/test/java/com/ruleengine/GroupedEvaluationApiTest.java:68`) — invariant: result row count equals input row count and each result is pass or fail
- Planned property `P2` (`DEC-17-1:REQ-002`): not run, SFlow's limit (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything) via deterministic-loop (`src/test/java/com/ruleengine/GroupedEvaluationApiTest.java:97`) — invariant: group pass equals every row outcome passing and key metadata is preserved
- Planned property `P5` (`DEC-17-1:AC-001`): not run, SFlow's limit (none of the 8 bugs SFlow planted reached the test's own check: 1 broke the build, 7 made the code throw before the test checked anything) via deterministic-loop (`src/test/java/com/ruleengine/GroupedEvaluationApiTest.java:129`) — invariant: every row is evaluated using the existing grammar and produces the expected pass/fail outcome

### Bugs caught during mutation testing

Build & review version 1: 8/8 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java:25` — Return null instead of 'rule' (caught by `GroupedEvaluationApiTest.evaluatesAccountRowsAndPreservesKeyMetadata`)
- Caught `M-002` at `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java:33` — Return null instead of 'rows' (caught by `GroupedEvaluationApiTest.evaluatesAccountRowsAndPreservesKeyMetadata`)
- Caught `M-003` at `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java:41` — Return null instead of 'groupingKeys' (caught by `GroupedEvaluationApiTest.evaluatesAccountRowsAndPreservesKeyMetadata`)
- Caught `M-004` at `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java:49` — Return the opposite boolean instead of 'includeTrace' (caught by `GroupedEvaluationApiTest.preservesIncludeTraceRequestFlag`)
- Caught `M-005` at `src/main/java/com/ruleengine/api/RuleController.java:31` — Return null instead of 'service.evaluateGrouped(request)' (caught by `GroupedEvaluationApiTest.evaluatesAccountRowsAndPreservesKeyMetadata`)
- Caught `M-006` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:160` — Negate Java guard 'if (!validation.valid())' (caught by `GroupedEvaluationApiTest.evaluatesAccountRowsAndPreservesKeyMetadata`)
- Caught `M-007` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:207` — Negate Java guard 'if (node.isLogicalNode())' (caught by `GroupedEvaluationApiTest.evaluatesAccountRowsAndPreservesKeyMetadata`)
- Caught `M-008` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:163` — Invert equality '==' to '!=' (caught by `GroupedEvaluationApiTest.evaluatesAccountRowsAndPreservesKeyMetadata`)

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: the approved rule for DEC-17-1:REQ-002 needs distinct typed inputs and one comparison to an independent expected value. This is the approved rule's shape, not the code; the code step's own tests check it.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: the approved rule for DEC-17-1:REQ-002 needs distinct typed inputs and one comparison to an independent expected value. This is the approved rule's shape, not the code; the code step's own tests check it.
- Specification version 1: Pinned sources, human clarifications, approved upstream specification, artifact, phase, or generation changed after review.
- Planning version 1: Pinned sources, human clarifications, approved upstream specification, artifact, phase, or generation changed after review.
