<!-- singularity-flow:change-story {"summary":"4 files and 11 functions changed, 8 tests; SFlow's run: 13 passed. Flagged: 1 failure approved hands-free.","steps":["implementation@1"]} -->
# What this change does: yxz, "evaluation groups (copy) (copy) (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-22 00:56 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Independent review reported 2 finding(s). Inspect the review before continuing.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity Rule json { "op": "AND", "terms": [ { "field": { "name": "account_type", "namespace": "accounts", "datasource": "CASGraphQL", "evaluation_group": "1" }, "operator": "equal_to", "value": "BROKERAGE" }, { "field": { "name": "balance", "namespace": "accounts", "datasource": "CASGraphQL", "evaluation_group": "1" }, "operator": "gt", "value": 10000 }, { "field": { "name": "status", "namespace": "accounts", "datasource": "CASGraphQL", "evaluation_group": "1" }, "operator": "equal_to", "value": "ACTIVE" } ] } Data : { "accounts": [ { "account_number": "ACC001", "account_type": "BROKERAGE", "balances": { "total": 25000, "available": 15000, "pending": 10000 }, "features": [ "MARGIN", "OPTIONS", "DIRECT_DEPOSIT" ] } ] }

Requirements:

- `YXZ:REQ-001` The existing rule-engine library/API shall evaluate all terms carrying the same evaluation-group identifier against one keyed row/group, rather than combining values from unrelated rows. *(S1)* For any: valid keyed namespace-array input and a rule whose terms share an evaluation-group identifier Rule: each term in a group is evaluated against the same group identity.
- `YXZ:REQ-002` The engine shall support the pinned rule metadata (`name`, `namespace`, `datasource`, and `evaluation_group`) and the pinned JSON namespace-array input, including nested paths such as `balances.total`. *(S1)*
- `YXZ:REQ-003` The engine shall return one outcome per valid evaluation group using the existing result model, preserving both matching and non-matching outcomes. *(S2)* For any: a set of valid groups Rule: result cardinality equals the number of evaluated groups.
- `YXZ:REQ-004` The engine shall reject missing or duplicate namespace-specific primary-key metadata with an explicit validation error and shall not emit a successful evaluation for invalid grouping metadata. *(S3)*
- `YXZ:REQ-005` The engine shall preserve existing operator and field-path semantics while evaluating grouped terms, including equality, greater-than comparison, and nested field lookup demonstrated by the pinned example. *(S1)*

Acceptance criteria:

- `YXZ:AC-001` Maven tests and functional tests based on the rule grammar shall cover matching and non-matching groups, nested fields, multiple groups, and missing or duplicate keys. *(S1, S2, S3)* [scope:SRI-e2761826092c] For any: the listed valid and invalid functional-test fixtures Rule: each fixture has an observable assertion for its expected per-group result or validation error.
- `YXZ:AC-002` Existing Maven test/build commands shall complete successfully with the grouped-evaluation behavior covered by the new functional tests. *(S1, S2, S3)*
- `YXZ:AC-003` No new application-facing adapter or CLI shall be introduced as part of this change. *(S1)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `YXZ:REQ-001`, `YXZ:REQ-003`, `YXZ:REQ-004`)

- **New** `RuleEvaluator.evaluateGrouped`: not described yet.
- **Edited** `RuleEvaluator.evaluateLeafNode`: not described yet.
- **New** `RuleEvaluator.collectGroupedNamespaces`: not described yet.
- **New** `RuleEvaluator.stringKeyedMap`: not described yet.
- **New** `RuleEvaluator.primaryKey`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/ConditionNode.java` (serves `YXZ:REQ-002`)

- **Edited** `ConditionNode.getField`: not described yet.
- **Edited** `ConditionNode.setField`: not described yet.
- **New** `ConditionNode.getFieldReference`: not described yet.

**New** `src/main/java/com/ruleengine/model/FieldReference.java` (serves `YXZ:REQ-002`)

- **New** `FieldReference.from`: not described yet.
- **New** `FieldReference.stringValue`: not described yet.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `YXZ:REQ-003`)

- **New** `RuleService.evaluateGrouped`: not described yet.

Removed: nothing.

## 5. How it was tested

**New** `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` (covers `YXZ:AC-001`, `YXZ:REQ-001`, `YXZ:REQ-002`, `YXZ:REQ-004`, `YXZ:REQ-005`)

- New test "evaluatesMatchingAndNonMatchingGroupsIndependently", covers `YXZ:AC-001`, `YXZ:REQ-001`
- New test "supportsNestedFieldsAndLegacyFieldStrings", covers `YXZ:AC-001`, `YXZ:REQ-002`
- New test "rejectsMissingAndDuplicatePrimaryKeys", covers `YXZ:AC-001`, `YXZ:REQ-004`
- New test "preservesExactGreaterThanBoundary", covers `YXZ:AC-001`, `YXZ:REQ-005`
- New test "p1GroupIsolationAcrossSeededInputs"
- New test "p2ResultCardinalityMatchesDistinctKeys"
- New test "p3InvalidKeysAreAlwaysRejected"
- New test "p4StrictGreaterThanHoldsAroundThreshold"

SFlow ran them on the delivered code (Build & review version 1): 13 passed.

### Property-based tests

Build & review version 1: 1/4 planned properties verified. Not proven: P2 (its property test 'p2ResultCardinalityMatchesDistinctKeys' completed 8 of 20 required checks); P3 (its property test 'p3InvalidKeysAreAlwaysRejected' completed 2 of 20 required checks); P4 (its property test 'p4StrictGreaterThanHoldsAroundThreshold' completed 3 of 20 required checks).

- Property test "p1GroupIsolationAcrossSeededInputs" (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:112`) · deterministic-loop · 200 cases · covers `YXZ:REQ-001`
- Property test "p3InvalidKeysAreAlwaysRejected" (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:152`) · deterministic-loop · 2 cases · covers `YXZ:REQ-004`
- Property test "p4StrictGreaterThanHoldsAroundThreshold" (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:172`) · deterministic-loop · 3 cases · covers `YXZ:REQ-005`
- Property test "p2ResultCardinalityMatchesDistinctKeys" (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:134`) · deterministic-loop · 8 cases · covers `YXZ:REQ-003`
- Planned property `P1` (`YXZ:REQ-001`): verified via deterministic-loop (200 cases) (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:112`) — Every term result for a returned group is computed from the same normalized key; swapping another group's row cannot change it.
- Planned property `P2` (`YXZ:REQ-003`): not proven: its property test 'p2ResultCardinalityMatchesDistinctKeys' completed 8 of 20 required checks via deterministic-loop (8 cases) (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:134`) — Number of returned `EvaluationResponse` values equals number of distinct evaluated group keys.
- Planned property `P3` (`YXZ:REQ-004`): not proven: its property test 'p3InvalidKeysAreAlwaysRejected' completed 2 of 20 required checks via deterministic-loop (2 cases) (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:152`) — Invalid grouping metadata is rejected and never produces a successful group result.
- Planned property `P4` (`YXZ:REQ-005`): not proven: its property test 'p4StrictGreaterThanHoldsAroundThreshold' completed 3 of 20 required checks via deterministic-loop (3 cases) (`src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java:172`) — A value equal to `10000` does not satisfy `gt 10000`, while a value greater than `10000` can satisfy it when other terms match.

### Bugs caught during mutation testing

Build & review version 1: 18/23 valid synthetic bugs caught, 2 uncaught.

- Caught `M-001` at `src/main/java/com/ruleengine/model/FieldReference.java:13` — Remove YXZ:REQ-002 implementation ('if (value instanceof String field) {') (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-003` at `src/main/java/com/ruleengine/model/FieldReference.java:28` — Invert equality '==' to '!=' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:101` — Negate Java guard 'if (!validation.valid())' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:256` — Invert equality '!=' to '==' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-006` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:283` — Invert equality '==' to '!=' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-009` at `src/main/java/com/ruleengine/model/ConditionNode.java:104` — Return empty string instead of 'getFieldReference().name()' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-010` at `src/main/java/com/ruleengine/model/ConditionNode.java:113` — Return null instead of 'FieldReference.from(field)' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-012` at `src/main/java/com/ruleengine/model/FieldReference.java:14` — Return null instead of 'new FieldReference(field, null, null, null)' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-013` at `src/main/java/com/ruleengine/model/FieldReference.java:28` — Return empty string instead of 'value == null ? null : value.toString()' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-014` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:105` — Invert equality '!=' to '==' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-016` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:286` — Negate Java guard 'if (node.isLogicalNode())' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-017` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:312` — Remove Java statement 'result.put(key, entry.getValue());' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-018` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:325` — Invert equality '==' to '!=' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-020` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:107` — Remove Java statement 'collectGroupedNamespaces(rule.getCondition(), namespaces);' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-021` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:257` — Remove Java statement 'fieldData = stringKeyedMap(namespaceRow, field.namespace());' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-023` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:314` — Return null instead of 'result' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Caught `M-024` at `src/main/java/com/ruleengine/model/FieldReference.java:24` — Return null instead of 'new FieldReference(null, null, null, null)' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-025` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:108` — Negate Java guard 'if (namespaces.isEmpty())' (caught by `RuleEvaluatorEvaluationGroupTest.evaluatesMatchingAndNonMatchingGroupsIndependently`)
- Uncaught `M-022` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:287` — Invert equality '!=' to '=='
- Uncaught `M-026` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:287` — Negate Java guard 'if (node.getCondition() != null)'

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.

## Flags to review

- Build & review version 1: changed tests do not contain required traceability tags: @ac:YXZ:AC-002
- Build & review version 1: Planned delivery is incomplete: YXZ:AC-002 (test paths/bindings: src/test/java/com/ruleengine/RuleEngineApiTest.java); YXZ:AC-003 (test paths/bindings: src/test/java/com/ruleengine/RuleEngineApiTest.java). Flagged for review (Story gate mode: Flag & continue).
- Build & review version 1: Property P2 for YXZ:REQ-003 is insufficient-inputs: Number of returned `EvaluationResponse` values equals number of distinct evaluated group keys..
- Build & review version 1: Property P3 for YXZ:REQ-004 is insufficient-inputs: Invalid grouping metadata is rejected and never produces a successful group result..
- Build & review version 1: Property P4 for YXZ:REQ-005 is insufficient-inputs: A value equal to `10000` does not satisfy `gt 10000`, while a value greater than `10000` can satisfy it when other terms match..
- Build & review version 1: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Build & review version 1: Bug stress-test survivor (M-022) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:287: Invert equality '!=' to '=='
- Build & review version 1: Bug stress-test survivor (M-026) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:287: Negate Java guard 'if (node.getCondition() != null)'
- Build & review version 1: Planned property P2 (YXZ:REQ-003) is insufficient-inputs: Number of returned `EvaluationResponse` values equals number of distinct evaluated group keys.
- Build & review version 1: Planned property P3 (YXZ:REQ-004) is insufficient-inputs: Invalid grouping metadata is rejected and never produces a successful group result.
- Build & review version 1: Planned property P4 (YXZ:REQ-005) is insufficient-inputs: A value equal to `10000` does not satisfy `gt 10000`, while a value greater than `10000` can satisfy it when other terms match.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
- Build & review version 1: No independent source-grounded review report exists.
