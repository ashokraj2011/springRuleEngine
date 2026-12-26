<!-- singularity-flow:change-story {"summary":"5 files and 17 functions changed, 10 tests; SFlow's run: 15 passed. Flagged: 1 failure approved hands-free.","steps":["implementation@1"]} -->
# What this change does: dec-27, "evaluation groups (copy) (copy) (copy) (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-26 23:24 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Independent review reported 2 finding(s). Inspect the review before continuing.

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

**Edited** `src/main/java/com/ruleengine/engine/FieldResolver.java`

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
- New test "rejectsDuplicateKeyFields", covers `DEC-27:AC-002`
- New test "rejectsIncompleteGroupedMetadata", covers `DEC-27:AC-002`
- New test "preservesDatasourceMetadataWhenReadingGroupedField", covers `DEC-27:REQ-002`
- New test "propertyRejectsMalformedGroupedPaths", covers `DEC-27:AC-002`
- New test "propertyKeepsGroupedRowsIndependent", covers `DEC-27:REQ-001`
- New test "preservesLegacyEvaluationAndEmptyGroupedResults", covers `DEC-27:REQ-002`

SFlow ran them on the delivered code (Build & review version 1): 15 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 0 of 3 planned properties; SFlow did not run the check that the test can fail for 3: P1 (it checks that repeat calls agree and inputs stay unchanged, which the answer-changing bugs SFlow plants never break); P2 (The test ran and can fail, but SFlow could not count the inputs it checked: 25 declared, not measured (SFlow's limit, not the test).); P3 (The test ran and can fail, but SFlow could not count the inputs it checked: 25 declared, not measured (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "propertyRejectsMalformedGroupedPaths" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:191`) · deterministic-loop · covers `DEC-27:AC-002`
- Property test "propertyKeepsGroupedRowsIndependent" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:206`) · deterministic-loop · covers `DEC-27:REQ-001`
- Property test "preservesLegacyEvaluationAndEmptyGroupedResults" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:223`) · deterministic-loop · covers `DEC-27:REQ-002`
- Planned property `P1` (`DEC-27:AC-002`): not run, SFlow's limit (it checks that repeat calls agree and inputs stay unchanged, which the answer-changing bugs SFlow plants never break) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:190`) — invalid-input-rejection: invalid grouped inputs use the repository validation/error path; empty arrays produce deterministic empty results.
- Planned property `P2` (`DEC-27:REQ-001`): not run, SFlow's limit (The test ran and can fail, but SFlow could not count the inputs it checked: 25 declared, not measured (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:206`) — invariant: each returned row matches every term in its group against that same row, and no non-matching row is returned.
- Planned property `P3` (`DEC-27:REQ-002`): not run, SFlow's limit (The test ran and can fail, but SFlow could not count the inputs it checked: 25 declared, not measured (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:223`) — invariant: supported paths resolve according to existing semantics and every grouped result retains the source row's key tuple.

### Bugs caught during mutation testing

Build & review version 1: 25/25 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/FieldResolver.java:52` — Negate Java guard 'if (hasUnbalancedBrackets(path))' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/FieldResolver.java:146` — Flip boundary comparison '<' to '<=' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:105` — Remove DEC-27:REQ-001 implementation ('collectLeaves(rule.getCondition(), leaves);') (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:74` — Negate Java guard 'if (hasEvaluationGroup(rule.getCondition()))' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-006` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:165` — Negate Java guard 'if (!key.exists())' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-007` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:176` — Invert equality '!=' to '==' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-008` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:180` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-009` at `src/main/java/com/ruleengine/engine/RuleValidator.java:51` — Remove DEC-27:REQ-003 implementation ('collectLeaves(root, leaves);') (caught by `RuleEngineApiTest.rejectsDuplicateKeyFields`)
- Caught `M-010` at `src/main/java/com/ruleengine/engine/RuleValidator.java:43` — Remove Java statement 'validateGroupedMetadata(rule.getCondition(), errors);' (caught by `RuleEngineApiTest.rejectsDuplicateKeyFields`)
- Caught `M-011` at `src/main/java/com/ruleengine/engine/RuleValidator.java:55` — Negate Java guard 'if (grouped.isEmpty())' (caught by `RuleEngineApiTest.rejectsDuplicateKeyFields`)
- Caught `M-012` at `src/main/java/com/ruleengine/engine/RuleValidator.java:91` — Invert equality '!=' to '==' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-014` at `src/main/java/com/ruleengine/model/ConditionNode.java:139` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-015` at `src/main/java/com/ruleengine/model/ConditionNode.java:175` — Return empty string instead of 'namespace' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-016` at `src/main/java/com/ruleengine/model/ConditionNode.java:183` — Return empty string instead of 'datasource' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-017` at `src/main/java/com/ruleengine/model/ConditionNode.java:191` — Return empty string instead of 'evaluationGroup' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-018` at `src/main/java/com/ruleengine/model/ConditionNode.java:199` — Return null instead of 'keyFields' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-019` at `src/main/java/com/ruleengine/engine/FieldResolver.java:53` — Return null instead of 'ResolvedField.missing()' (caught by `RuleEngineApiTest.resolverRejectsUnbalancedBracketPaths`)
- Caught `M-020` at `src/main/java/com/ruleengine/engine/FieldResolver.java:147` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-021` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:75` — Return null instead of 'evaluateGrouped(rule, safeData, includeTrace,...' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-022` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:115` — Flip boolean 'false' to 'true' (caught by `RuleEngineApiTest.preservesLegacyEvaluationAndEmptyGroupedResults`)
- Caught `M-023` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:168` — Remove Java statement 'keys.put(keyField, key.value());' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-024` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:176` — Flip logical operator '&&' to '||' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-025` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:183` — Negate Java guard 'if (!node.isLogicalNode())' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-026` at `src/main/java/com/ruleengine/engine/RuleValidator.java:59` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.evaluatesGroupedRowsAndPreservesKeys`)
- Caught `M-027` at `src/main/java/com/ruleengine/engine/RuleValidator.java:92` — Invert equality '!=' to '==' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
