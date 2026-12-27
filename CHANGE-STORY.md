<!-- singularity-flow:change-story {"summary":"5 files and 17 functions changed, 14 tests; SFlow's run: 19 passed. Flagged: 1 failure approved hands-free.","steps":["implementation@2"]} -->
# What this change does: dec-27, "evaluation groups (copy) (copy) (copy) (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v2, published 2026-12-27 01:07 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 2: Independent review skipped with 0 of 0 packets received. No review credit.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity Rule json { "op": "AND", "terms": [ { "field": { "name": "account_type", "namespace": "accounts", "datasource": "CASGraphQL", "evaluation_group": "1" }, "operator": "equal_to", "value": "BROKERAGE" }, { "field": { "name": "balance", "namespace": "accounts", "datasource": "CASGraphQL", "evaluation_group": "1" }, "operator": "gt", "value": 10000 }, { "field": { "name": "status", "namespace": "accounts", "datasource": "CASGraphQL", "evaluation_group": "1" }, "operator": "equal_to", "value": "ACTIVE" } ] } Data : { "accounts": [ { "account_number": "ACC001", "account_type": "BROKERAGE", "balances": { "total": 25000, "available": 15000, "pending": 10000 }, "features": [ "MARGIN", "OPTIONS", "DIRECT_DEPOSIT" ] } ] }

Requirements:

- `DEC-27:REQ-001` Group terms by their declared namespace and evaluation-group metadata, and evaluate all terms in a group against the same data row while preserving that row's key metadata. *(S1)* [scope:SRI-e2761826092c] For any: namespace array with zero or more records and a valid grouped rule Rule: each group evaluation is row-wise, and a row matches only when all terms in the group match that same row.
- `DEC-27:REQ-002` Support key tuples and existing nested-field grammar without changing existing non-grouped rule behavior. *(S1, S2)* For any: valid key metadata and a field path accepted by the existing grammar Rule: the evaluation result retains the key tuple and resolves the field according to existing path semantics.
- `DEC-27:REQ-003` Reject or represent invalid grouped inputs using repository-standard validation/error behavior rather than silently succeeding. *(S2)*

Acceptance criteria:

- `DEC-27:AC-001` Maven tests and functional tests based on the rule grammar demonstrate matching and non-matching rows across multiple inputs, including key metadata and nested supported fields. *(S1)*
- `DEC-27:AC-002` Functional tests demonstrate explicit handling of malformed rules, missing or duplicate group/key metadata, unsupported paths, and empty arrays. *(S2)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/engine/FieldResolver.java` (serves `DEC-27:AC-001`, `DEC-27:REQ-002`)

- **Edited** `FieldResolver.resolve`: not described yet. Also adds a small helper, `FieldResolver.hasUnbalancedBrackets`, used only here.

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `DEC-27:REQ-001`)

- **Edited** `RuleEvaluator.evaluate`: not described yet. Also adds a small helper, `RuleEvaluator.evaluateGrouped`, used only here. Also adds a small helper, `RuleEvaluator.hasEvaluationGroup`, used only here.
- **New** `RuleEvaluator.extractKeys`: not described yet.
- **New** `RuleEvaluator.collectLeaves`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleValidator.java` (serves `DEC-27:REQ-003`)

- **Edited** `RuleValidator.validate`: not described yet.
- **New** `RuleValidator.validateGroupedMetadata`: not described yet. Also adds a small helper, `RuleValidator.hasUnbalancedBrackets`, used only here. Also adds a small helper, `RuleValidator.collectLeaves`, used only here.
- **New** `RuleValidator.hasGroupedMetadata`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/ConditionNode.java`

- **Edited** `ConditionNode.setField`: not described yet.
- **New** `ConditionNode.stringValue`: not described yet.
- **New** `ConditionNode.getNamespace`: not described yet.
- **New** `ConditionNode.setNamespace`: not described yet.
- **New** `ConditionNode.getDatasource`: not described yet.
- **New** `ConditionNode.setDatasource`: not described yet.
- **New** `ConditionNode.getEvaluationGroup`: not described yet.
- **New** `ConditionNode.setEvaluationGroup`: not described yet.
- **New** `ConditionNode.getKeyFields`: not described yet.
- **New** `ConditionNode.setKeyFields`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/EvaluationResponse.java`

- No function was added, changed or removed; other lines changed.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `DEC-27:AC-001`, `DEC-27:AC-002`, `DEC-27:REQ-001`, `DEC-27:REQ-002`, `DEC-27:REQ-003`)

- New test "evaluatesGroupedRowsAndPreservesKeys", covers `DEC-27:AC-001`, `DEC-27:REQ-001`
- New test "rejectsGroupedRowsWithMissingOrDuplicateKeys", covers `DEC-27:AC-002`, `DEC-27:REQ-003`
- New test "rejectsMalformedGroupedFieldPath", covers `DEC-27:AC-002`
- New test "resolverRejectsUnbalancedBracketPaths", covers `DEC-27:AC-002`
- New test "resolverRejectsNullPaths", covers `DEC-27:AC-001`
- New test "rejectsDuplicateKeyFields", covers `DEC-27:AC-002`
- New test "rejectsNonStringKeyFields", covers `DEC-27:AC-002`
- New test "rejectsIncompleteGroupedMetadata", covers `DEC-27:AC-002`
- New test "rejectsMissingGroupedNamespace", covers `DEC-27:AC-002`
- New test "rejectsMixedGroupedAndLegacyLeaves", covers `DEC-27:AC-002`
- New test "preservesDatasourceMetadataWhenReadingGroupedField", covers `DEC-27:REQ-002`
- New test "propertyRejectsMalformedGroupedPaths", covers `DEC-27:AC-002`
- New test "propertyKeepsGroupedRowsIndependent", covers `DEC-27:REQ-001`
- New test "preservesLegacyEvaluationAndEmptyGroupedResults", covers `DEC-27:REQ-002`

SFlow ran them on the delivered code (Build & review version 2): 19 passed.

### Property-based tests

Build & review version 2: Ran in part: The property checks verified 0 of 3 planned properties; SFlow did not run the check that the test can fail for 3: P1 (SFlow could not find the function this property targets among the changed files); P2 (SFlow could not find the function this property targets among the changed files); P3 (The test ran and can fail, but SFlow could not count the inputs it checked: 25 declared, not measured (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "propertyRejectsMalformedGroupedPaths" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:234`) · deterministic-loop · covers `DEC-27:AC-002`
- Property test "propertyKeepsGroupedRowsIndependent" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:249`) · deterministic-loop · covers `DEC-27:REQ-001`
- Property test "preservesLegacyEvaluationAndEmptyGroupedResults" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:266`) · deterministic-loop · covers `DEC-27:REQ-002`
- Planned property `P1` (`DEC-27:AC-002`): not run, SFlow's limit (SFlow could not find the function this property targets among the changed files) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:233`) — invalid-input-rejection: invalid grouped inputs use the repository validation/error path; empty arrays produce deterministic empty results.
- Planned property `P2` (`DEC-27:REQ-001`): not run, SFlow's limit (SFlow could not find the function this property targets among the changed files) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:249`) — invariant: each returned row matches every term in its group against that same row, and no non-matching row is returned.
- Planned property `P3` (`DEC-27:REQ-002`): not run, SFlow's limit (The test ran and can fail, but SFlow could not count the inputs it checked: 25 declared, not measured (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:266`) — invariant: supported paths resolve according to existing semantics and every grouped result retains the source row's key tuple.

### Bugs caught during mutation testing

Build & review version 2: 11/11 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/FieldResolver.java:42` — Remove DEC-27:AC-001 implementation ('if (data == null || rawPath == null || rawPath.isBlank()) {') (caught by `RuleEngineApiTest.resolverRejectsNullPaths`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/FieldResolver.java:54` — Negate Java guard 'if (hasUnbalancedBrackets(path))' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/FieldResolver.java:148` — Flip boundary comparison '<' to '<=' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/RuleValidator.java:52` — Remove DEC-27:REQ-003 implementation ('collectLeaves(root, leaves);') (caught by `RuleEngineApiTest.rejectsDuplicateKeyFields`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/RuleValidator.java:44` — Remove Java statement 'validateGroupedMetadata(rule.getCondition(), errors);' (caught by `RuleEngineApiTest.rejectsDuplicateKeyFields`)
- Caught `M-006` at `src/main/java/com/ruleengine/engine/RuleValidator.java:56` — Negate Java guard 'if (grouped.isEmpty())' (caught by `RuleEngineApiTest.rejectsDuplicateKeyFields`)
- Caught `M-007` at `src/main/java/com/ruleengine/engine/RuleValidator.java:95` — Invert equality '!=' to '==' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-009` at `src/main/java/com/ruleengine/model/ConditionNode.java:138` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-010` at `src/main/java/com/ruleengine/model/ConditionNode.java:174` — Return empty string instead of 'namespace' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-011` at `src/main/java/com/ruleengine/model/ConditionNode.java:182` — Return empty string instead of 'datasource' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-012` at `src/main/java/com/ruleengine/model/ConditionNode.java:190` — Return empty string instead of 'evaluationGroup' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)

### Independent check from the approved Specification

Build & review version 2: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.

## Flags to review

- Build & review version 2: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
- Build & review version 2: Pinned sources, human clarifications, approved upstream specification, artifact, phase, or generation changed after review.
