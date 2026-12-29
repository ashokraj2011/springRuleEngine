<!-- singularity-flow:change-story {"summary":"4 files and 16 functions changed, 11 tests; SFlow's run: 16 passed.","steps":["implementation@1"]} -->
# What this change does: pre-filter, "Introduce pre-filter"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-29 08:18 UTC.

## 1. What we had to do

Sometimes we need to order the items based on a data or some attribute and take last or first n-rows and use it for rule evaluation We need to implement a filter logic before the rule evaluatun

Requirements:

- `PRE-FILTER:REQ-001` The rule-evaluation configuration or DSL must support a pre-filter step that applies before rule evaluation and receives the configured sort attribute, direction, and limit. *(S1, S2, S3, S4)*
- `PRE-FILTER:REQ-002` The pre-filter must sort by the configured attribute in ascending or descending order and select the first or last N items according to the configured direction. *(S1, S2)*
- `PRE-FILTER:REQ-003` The pre-filter must handle equal and missing values deterministically: equal values retain input order, and null or missing values remain at the end. *(S3)* [scope:SRI-0da7196a213c]
- `PRE-FILTER:REQ-004` The pre-filter must reject negative N values before rule evaluation starts. *(S4)*

Acceptance criteria:

- `PRE-FILTER:AC-002` When N is zero, the pre-filter must return no items and rule evaluation must receive no items. *(S3)*
- `PRE-FILTER:AC-001` Unit tests must cover ascending and descending sorting, first-N and last-N selection, limit boundaries, equal-value ties, missing values, negative limits, and integration with rule evaluation. [scope:SRI-302075ced360] *(S1, S2, S3, S4)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**New** `src/main/java/com/ruleengine/engine/PreFilter.java` (serves `PRE-FILTER:AC-002`, `PRE-FILTER:REQ-002`, `PRE-FILTER:REQ-003`, `PRE-FILTER:REQ-004`)

- **New** `PreFilter.PreFilter`: not described yet.
- **New** `PreFilter.apply`: not described yet.
- **New** `PreFilter.comparator`: not described yet. Also adds a small helper, `PreFilter.compareValues`, used only here.
- **New** `PreFilter.resolve`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/EvaluationRequest.java` (serves `PRE-FILTER:REQ-001`)

- **New** `EvaluationRequest.getPreFilter`: not described yet.
- **New** `EvaluationRequest.setPreFilter`: not described yet.

**New** `src/main/java/com/ruleengine/model/PreFilter.java`

- **New** `PreFilter.PreFilter`: not described yet.
- **New** `PreFilter.getSortAttribute`: not described yet.
- **New** `PreFilter.setSortAttribute`: not described yet.
- **New** `PreFilter.getSortDirection`: not described yet.
- **New** `PreFilter.setSortDirection`: not described yet.
- **New** `PreFilter.getSelection`: not described yet.
- **New** `PreFilter.setSelection`: not described yet.
- **New** `PreFilter.getLimit`: not described yet.
- **New** `PreFilter.setLimit`: not described yet.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `PRE-FILTER:REQ-001`)

- **Edited** `RuleService.evaluateAdHoc`: not described yet.

Removed: nothing.

## 5. How it was tested

**New** `src/test/java/com/ruleengine/PreFilterTest.java` (covers `PRE-FILTER:AC-001`, `PRE-FILTER:AC-002`, `PRE-FILTER:REQ-001`, `PRE-FILTER:REQ-002`, `PRE-FILTER:REQ-003`, `PRE-FILTER:REQ-004`)

- New test "sortsAscendingFirstNAndKeepsTiesStableWithMissingValuesLast", covers `PRE-FILTER:AC-001`, `PRE-FILTER:REQ-003`
- New test "selectsLastNInDescendingOrder", covers `PRE-FILTER:AC-001`, `PRE-FILTER:REQ-002`
- New test "zeroLimitReturnsNoItems", covers `PRE-FILTER:AC-001`, `PRE-FILTER:AC-002`
- New test "negativeLimitIsRejected", covers `PRE-FILTER:AC-001`, `PRE-FILTER:REQ-004`
- New test "seededSelectionPropertyAcrossCollectionSizes", covers `PRE-FILTER:REQ-002`
- New test "comparesStringAndMixedValuesDeterministically", covers `PRE-FILTER:REQ-002`, `PRE-FILTER:REQ-003`
- New test "seededMissingAndTiePropertyKeepsStableDeterministicOrder", covers `PRE-FILTER:REQ-003`
- New test "seededNegativeLimitPropertyIsAlwaysRejected", covers `PRE-FILTER:REQ-004`
- New test "nestedAttributeAndRequestPreFilterValuesRemainExact", covers `PRE-FILTER:REQ-001`

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `PRE-FILTER:AC-001`, `PRE-FILTER:AC-002`, `PRE-FILTER:REQ-001`, `PRE-FILTER:REQ-002`)

- New test "preFiltersItemsBeforeAdHocRuleEvaluation", covers `PRE-FILTER:AC-001`, `PRE-FILTER:REQ-002`
- New test "zeroLimitPreventsItemsFromRuleEvaluation", covers `PRE-FILTER:AC-001`, `PRE-FILTER:AC-002`

SFlow ran them on the delivered code (Build & review version 1): 16 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 1 of 3 planned properties; SFlow did not run the check that the test can fail for 2: P1 (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).); P2 (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "seededSelectionPropertyAcrossCollectionSizes" (`src/test/java/com/ruleengine/PreFilterTest.java:85`) · deterministic-loop · covers `PRE-FILTER:REQ-002`
- Property test "seededMissingAndTiePropertyKeepsStableDeterministicOrder" (`src/test/java/com/ruleengine/PreFilterTest.java:130`) · deterministic-loop · covers `PRE-FILTER:REQ-003`
- Property test "seededNegativeLimitPropertyIsAlwaysRejected" (`src/test/java/com/ruleengine/PreFilterTest.java:162`) · deterministic-loop · 198 cases · covers `PRE-FILTER:REQ-004`
- Planned property `P1` (`PRE-FILTER:REQ-002`): not run, SFlow's limit (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/PreFilterTest.java:85`) — selected size is zero for N zero, otherwise min(N, collection size); selected items are in configured first/last sort order
- Planned property `P2` (`PRE-FILTER:REQ-003`): not run, SFlow's limit (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/PreFilterTest.java:130`) — equal values preserve input order and null or missing values follow present values
- Planned property `P3` (`PRE-FILTER:REQ-004`): verified via deterministic-loop (198 cases) (`src/test/java/com/ruleengine/PreFilterTest.java:162`) — every negative N rejects pre-filter construction or execution before rule evaluation

### Bugs caught during mutation testing

Build & review version 1: 28/28 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/PreFilter.java:20` — Invert equality '==' to '!=' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/PreFilter.java:54` — Invert equality '==' to '!=' (caught by `PreFilterTest.seededMissingAndTiePropertyKeepsStableDeterministicOrder`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/PreFilter.java:73` — Invert equality '==' to '!=' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/PreFilter.java:91` — Return the negated value instead of 'new BigDecimal(leftNumber.toString()).compare...' (caught by `PreFilterTest.selectsLastNInDescendingOrder`)
- Caught `M-005` at `src/main/java/com/ruleengine/model/PreFilter.java:35` — Return empty string instead of 'sortAttribute' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-006` at `src/main/java/com/ruleengine/model/PreFilter.java:43` — Return null instead of 'sortDirection' (caught by `PreFilterTest.selectsLastNInDescendingOrder`)
- Caught `M-007` at `src/main/java/com/ruleengine/model/PreFilter.java:51` — Return null instead of 'selection' (caught by `PreFilterTest.selectsLastNInDescendingOrder`)
- Caught `M-008` at `src/main/java/com/ruleengine/model/PreFilter.java:59` — Return the negated value instead of 'limit' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-009` at `src/main/java/com/ruleengine/model/EvaluationRequest.java:57` — Return null instead of 'preFilter' (caught by `PreFilterTest.nestedAttributeAndRequestPreFilterValuesRemainExact`)
- Caught `M-010` at `src/main/java/com/ruleengine/service/RuleService.java:44` — Return null instead of 'evaluator.evaluate(request.getRule(), data, r...' (caught by `RuleEngineApiTest.preFiltersItemsBeforeAdHocRuleEvaluation`)
- Caught `M-011` at `src/main/java/com/ruleengine/engine/PreFilter.java:21` — Return null instead of 'data' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-012` at `src/main/java/com/ruleengine/engine/PreFilter.java:54` — Flip logical operator '&&' to '||' (caught by `PreFilterTest.seededMissingAndTiePropertyKeepsStableDeterministicOrder`)
- Caught `M-013` at `src/main/java/com/ruleengine/engine/PreFilter.java:81` — Negate Java guard 'if (!currentMap.containsKey(segment))' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-014` at `src/main/java/com/ruleengine/engine/PreFilter.java:94` — Return the negated value instead of 'leftString.compareTo(rightString)' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-015` at `src/main/java/com/ruleengine/engine/PreFilter.java:23` — Flip boundary comparison '<' to '<=' (caught by `PreFilterTest.zeroLimitReturnsNoItems`)
- Caught `M-016` at `src/main/java/com/ruleengine/engine/PreFilter.java:57` — Invert equality '==' to '!=' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-017` at `src/main/java/com/ruleengine/engine/PreFilter.java:84` — Remove Java statement 'current = currentMap.get(segment);' (caught by `PreFilterTest.nestedAttributeAndRequestPreFilterValuesRemainExact`)
- Caught `M-018` at `src/main/java/com/ruleengine/engine/PreFilter.java:96` — Return the negated value instead of 'left.toString().compareTo(right.toString())' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-019` at `src/main/java/com/ruleengine/engine/PreFilter.java:23` — Negate Java guard 'if (config.getLimit() < 0)' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-020` at `src/main/java/com/ruleengine/engine/PreFilter.java:60` — Invert equality '==' to '!=' (caught by `PreFilterTest.selectsLastNInDescendingOrder`)
- Caught `M-021` at `src/main/java/com/ruleengine/engine/PreFilter.java:86` — Return null instead of 'current' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-022` at `src/main/java/com/ruleengine/engine/PreFilter.java:27` — Invert equality '==' to '!=' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-023` at `src/main/java/com/ruleengine/engine/PreFilter.java:61` — Return the negated value instead of '-1' (caught by `PreFilterTest.seededMissingAndTiePropertyKeepsStableDeterministicOrder`)
- Caught `M-024` at `src/main/java/com/ruleengine/engine/PreFilter.java:36` — Remove Java statement 'sorted.sort(comparator(config));' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-025` at `src/main/java/com/ruleengine/engine/PreFilter.java:65` — Invert equality '==' to '!=' (caught by `PreFilterTest.comparesStringAndMixedValuesDeterministically`)
- Caught `M-026` at `src/main/java/com/ruleengine/engine/PreFilter.java:40` — Invert equality '==' to '!=' (caught by `PreFilterTest.selectsLastNInDescendingOrder`)
- Caught `M-027` at `src/main/java/com/ruleengine/engine/PreFilter.java:41` — Flip arithmetic operator '-' to '+' (caught by `PreFilterTest.selectsLastNInDescendingOrder`)
- Caught `M-028` at `src/main/java/com/ruleengine/engine/PreFilter.java:42` — Invert equality '==' to '!=' (caught by `PreFilterTest.selectsLastNInDescendingOrder`)

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: The approved plan and specification need a supported holdout interface and executable rules. The rule for PRE-FILTER:REQ-004 cannot run as an independent check: it calls rejected, which the sflow-holdout block does not name.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: The approved plan and specification need a supported holdout interface and executable rules. The rule for PRE-FILTER:REQ-004 cannot run as an independent check: it calls rejected, which the sflow-holdout block does not name.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
