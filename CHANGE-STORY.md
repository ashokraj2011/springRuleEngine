<!-- singularity-flow:change-story {"summary":"8 files and 24 functions changed, 9 tests; SFlow's run: 14 passed.","steps":["implementation@1"]} -->
# What this change does: ashok-2701, "Introduce pre-filter (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2027-01-02 13:32 UTC.

## 1. What we had to do

Sometimes we need to order the items based on a data or some attribute and take last or first n-rows and use it for rule evaluation We need to implement a filter logic before the rule evaluatun

Requirements:

- `ASHOK-2701:REQ-001` The optional pre-filter on the existing rule-evaluation input orders items by a selected attribute using attribute value types already supported by the evaluator; equal values retain original input order. *(S1)*
- `ASHOK-2701:REQ-002` Before rule evaluation, the filter selects the first or last N items from the ordered items and supplies only those selected items to evaluation. *(S1)*
- `ASHOK-2701:REQ-003` When the pre-filter is omitted, rule evaluation proceeds unchanged. *(S2)*
- `ASHOK-2701:REQ-004` Invalid pre-filter configuration, including invalid N, is rejected before rule evaluation. *(S3)*
- `ASHOK-2701:REQ-005` N = 0 selects no items, while N greater than the available item count selects all available items. *(S2)*

Acceptance criteria:

- `ASHOK-2701:AC-001` Unit tests verify ordering and tie behavior, first/last selection before rule evaluation, omitted-filter behavior, N boundary behavior, and rejection of invalid configuration. *(S1, S2, S3)* [scope:SRI-302075ced360]

## 2. How it works

Added an optional pre-filter to existing rule-evaluation requests. A shared processor copies and filters a top-level row collection before the evaluator, using stable attribute ordering and rejecting invalid configuration with HTTP 400; omitted filters preserve existing behavior.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step named none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` (serves `ASHOK-2701:REQ-004`)

- **New** `GlobalExceptionHandler.invalidPreFilter`: not described yet.

**New** `src/main/java/com/ruleengine/engine/PreFilterException.java`

And src/main/java/com/ruleengine/api/GlobalExceptionHandler.java surface invalid filter settings as HTTP 400 (ASHOK-2701:REQ-004).

- **New** `PreFilterException.PreFilterException`

**New** `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` (serves `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003`, `ASHOK-2701:REQ-004`, `ASHOK-2701:REQ-005`)

- **New** `PreFilterProcessor.PreFilterProcessor`: not described yet.
- **New** `PreFilterProcessor.apply`: not described yet. Also adds a small helper, `PreFilterProcessor.compareValues`, used only here. Also adds a small helper, `PreFilterProcessor.toStringKeyedMap`, used only here.
- **New** `PreFilterProcessor.validateConfiguration`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` (serves `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-003`)

- **New** `BatchEvaluationRequest.getPreFilter`: not described yet.
- **New** `BatchEvaluationRequest.setPreFilter`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/EvaluationRequest.java` (serves `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-003`)

- **New** `EvaluationRequest.getPreFilter`: not described yet.
- **New** `EvaluationRequest.setPreFilter`: not described yet.

**New** `src/main/java/com/ruleengine/model/PreFilter.java` (serves `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`)

And src/main/java/com/ruleengine/engine/PreFilterProcessor.java add the optional sort/slice input and defensive stable selection logic (ASHOK-2701:REQ-001, ASHOK-2701:REQ-002, ASHOK-2701:REQ-004, ASHOK-2701:REQ-005).

- **New** `PreFilter.getCollectionField`, `PreFilter.setCollectionField`, `PreFilter.getSortAttribute`, `PreFilter.setSortAttribute`, `PreFilter.getN`, `PreFilter.setN`, `PreFilter.getSelection`, `PreFilter.setSelection`

**Edited** `src/main/java/com/ruleengine/model/SavedRuleEvaluationRequest.java` (serves `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-003`)

- **New** `SavedRuleEvaluationRequest.getPreFilter`: not described yet.
- **New** `SavedRuleEvaluationRequest.setPreFilter`: not described yet.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003`)

Applies filtering before each ad-hoc, batch, and stored-rule evaluator path (ASHOK-2701:REQ-002, ASHOK-2701:REQ-003).

- **Edited** `RuleService.RuleService`, `RuleService.evaluateAdHoc`, `RuleService.evaluateBatch`, `RuleService.evaluateStoredRule`, `RuleService.evaluateAllStoredRules`

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `ASHOK-2701:AC-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003`, `ASHOK-2701:REQ-004`)

- New test "preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation", covers `ASHOK-2701:AC-001`, `ASHOK-2701:REQ-002`
- New test "preFilterIsAppliedToBatchAndStoredRuleEvaluation", covers `ASHOK-2701:REQ-002`
- New test "invalidPreFilterIsRejectedBeforeEvaluation", covers `ASHOK-2701:REQ-004`

**New** `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` (covers `ASHOK-2701:AC-001`, `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-004`, `ASHOK-2701:REQ-005`)

- New test "p1OrdersSupportedValuesStablyAcrossSeededInputs", covers `ASHOK-2701:REQ-001`
- New test "p2SelectsTheRequestedStablePrefixOrSuffixAcrossSeededInputs", covers `ASHOK-2701:REQ-002`
- New test "p3HandlesZeroAndOversizedNAcrossSeededInputs", covers `ASHOK-2701:REQ-005`
- New test "ordersTemporalAndStringValuesAndRetainsInputOrderForTies", covers `ASHOK-2701:REQ-001`
- New test "rejectsInvalidFilterConfigurationAndUnsupportedSortValues", covers `ASHOK-2701:REQ-004`
- New test "acceptanceBehaviorPreservesCopyAndNoFilterSemantics", covers `ASHOK-2701:AC-001`

SFlow ran them on the delivered code (Build & review version 1): 14 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 2 of 3 planned properties; SFlow did not run the check that the test can fail for 1: P3 (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs it on the code approval, or run the checks again once what stopped it is fixed.

- Property test "p2SelectsTheRequestedStablePrefixOrSuffixAcrossSeededInputs" (`src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java:45`) · deterministic-loop · 198 cases · covers `ASHOK-2701:REQ-002`
- Property test "p1OrdersSupportedValuesStablyAcrossSeededInputs" (`src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java:25`) · deterministic-loop · 194 cases · covers `ASHOK-2701:REQ-001`
- Property test "p3HandlesZeroAndOversizedNAcrossSeededInputs" (`src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java:71`) · deterministic-loop · covers `ASHOK-2701:REQ-005`
- Planned property `P1` (`ASHOK-2701:REQ-001`): verified via deterministic-loop (194 cases) (`src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java:25`) — Output keys are ordered ascending and equal-key rows retain their relative input order.
- Planned property `P2` (`ASHOK-2701:REQ-002`): verified via deterministic-loop (198 cases) (`src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java:45`) — Output is the selected prefix or suffix of the stable ordered input and contains no other rows.
- Planned property `P3` (`ASHOK-2701:REQ-005`): not run, SFlow's limit (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java:71`) — N = 0 returns no rows; N above input size returns all rows in order.

### Bugs caught during mutation testing

Build & review version 1: 11/12 valid synthetic bugs caught. Ran in part: The stress test finished 11 of 12 planted bugs (11 caught; 1 sat on lines no test reached, its independent check gave no result), so it is not passed. Way on: run it again (the planted bugs that finished are kept for the same code), or the approver weighs it on the code approval.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/PreFilterProcessor.java:86` — Remove ASHOK-2701:REQ-004 implementation ('if (data == null) {') (caught by `PreFilterProcessorTest.rejectsInvalidFilterConfigurationAndUnsupportedSortValues`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/PreFilterProcessor.java:109` — Remove ASHOK-2701:REQ-001 implementation ('if (comparison.isEmpty()) {') (caught by `PreFilterProcessorTest.rejectsInvalidFilterConfigurationAndUnsupportedSortValues`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/PreFilterProcessor.java:37` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/PreFilterProcessor.java:86` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/PreFilterProcessor.java:108` — Flip boolean 'true' to 'false' (caught by `PreFilterProcessorTest.ordersTemporalAndStringValuesAndRetainsInputOrderForTies`)
- Caught `M-006` at `src/main/java/com/ruleengine/engine/PreFilterProcessor.java:124` — Remove Java statement 'stringKeyed.put(key, entry.getValue());' (caught by `RuleEngineApiTest.preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation`)
- Caught `M-007` at `src/main/java/com/ruleengine/model/PreFilter.java:33` — Return empty string instead of 'collectionField' (caught by `RuleEngineApiTest.preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation`)
- Caught `M-008` at `src/main/java/com/ruleengine/model/PreFilter.java:43` — Return empty string instead of 'sortAttribute' (caught by `RuleEngineApiTest.preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation`)
- Caught `M-009` at `src/main/java/com/ruleengine/model/PreFilter.java:53` — Return the negated value instead of 'n' (caught by `RuleEngineApiTest.preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation`)
- Caught `M-010` at `src/main/java/com/ruleengine/model/PreFilter.java:63` — Return null instead of 'selection' (caught by `RuleEngineApiTest.preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation`)
- Caught `M-012` at `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java:50` — Return null instead of 'preFilter' (caught by `RuleEngineApiTest.preFilterIsAppliedToBatchAndStoredRuleEvaluation`)

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
