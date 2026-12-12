<!-- singularity-flow:change-story {"summary":"4 files and 12 functions changed, 9 tests; SFlow's run: 14 passed.","steps":["implementation@1"]} -->
# What this change does: eval-groups, "evaluation groups"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-12 23:04 UTC.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .

Requirements:

- `EVAL-GROUPS:REQ-001` `ConditionNode` and `RuleValidator` shall support dedicated evaluation-group fields (`group` path string, `matchMode` supporting `ALL`, `ANY`, and `NONE`, and non-empty `conditions` list) and reject nodes that mix `group` with `logic` or leaf (`field`/`operator`) properties or omit required group fields. *(S4)*
- `EVAL-GROUPS:REQ-002` `RuleEvaluator` shall resolve the collection at `group` from `EvaluationRequest.data` as a list of object/map rows and evaluate each row independently against the group's `conditions` (conjunction of child conditions per row) using row-relative field resolution only. *(S1)*
- `EVAL-GROUPS:REQ-003` `RuleEvaluator` shall apply quantifier semantics across evaluated rows such that `ANY` matches when at least one row satisfies `conditions`, `ALL` matches when every row satisfies `conditions`, and `NONE` matches when zero rows satisfy `conditions`. *(S2)*
- `EVAL-GROUPS:REQ-004` When the `group` path is missing, `null`, or resolves to an empty list, `RuleEvaluator` shall return `false` for `ANY`, `false` for `ALL` (vacuous guard), and `true` for `NONE`; when the `group` value is not a list/collection or contains a non-map/non-object element, evaluation shall fail with `RuleValidationException`. *(S3, S4)*
- `EVAL-GROUPS:REQ-005` `RuleEvaluator` shall return standard boolean `matched` results, resolve `onMatch` / `onNoMatch` templates against `EvaluationRequest.data`, and emit a summary `ConditionTrace` for the evaluation-group node when `includeTrace=true` without exposing per-row matched indices in output templates. *(S1)*

Acceptance criteria:

- `EVAL-GROUPS:AC-001` Evaluating a rule with `group: "accounts"`, `matchMode: "ANY"`, and predicates `balance > 100` and `status == "ACTIVE"` returns `matched: true` when one account row satisfies both predicates and `matched: false` when the predicates are satisfied only across different rows. *(S1)*
- `EVAL-GROUPS:AC-002` Evaluating `ALL`, `ANY`, and `NONE` evaluation-group rules against matching, non-matching, empty/null (`ANY=false`, `ALL=false`, `NONE=true`), and malformed/non-object group inputs produces the specified boolean outcomes and `RuleValidationException` (HTTP 400) errors. *(S2, S3, S4)*
- `EVAL-GROUPS:AC-003` Maven unit tests and Spring Boot MockMvc functional tests (`mvn test`) verify the evaluation-group rule grammar across `RuleValidator`, `RuleEvaluator`, and `/api/evaluate` endpoints. *(S1)* [scope:SRI-e2761826092c]

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `EVAL-GROUPS:AC-001`, `EVAL-GROUPS:AC-002`, `EVAL-GROUPS:REQ-002`, `EVAL-GROUPS:REQ-003`, `EVAL-GROUPS:REQ-004`, `EVAL-GROUPS:REQ-005`)

- **Edited** `RuleEvaluator.evaluateNode`: not described yet.
- **New** `RuleEvaluator.evaluateGroupNode`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleValidator.java` (serves `EVAL-GROUPS:AC-002`, `EVAL-GROUPS:REQ-001`)

- **Edited** `RuleValidator.validateCondition`: not described yet. Also adds a small helper, `RuleValidator.validateGroupNode`, used only here.

**Edited** `src/main/java/com/ruleengine/model/ConditionNode.java` (serves `EVAL-GROUPS:AC-003`, `EVAL-GROUPS:REQ-001`)

- **New** `ConditionNode.group`: not described yet.
- **New** `ConditionNode.group`: not described yet.
- **New** `ConditionNode.isGroupNode`: not described yet.
- **New** `ConditionNode.getMatchModeOrDefault`: not described yet.
- **Edited** `ConditionNode.isLeafNode`: not described yet.
- **New** `ConditionNode.getGroup`: not described yet.
- **New** `ConditionNode.setGroup`: not described yet.
- **New** `ConditionNode.getMatchMode`: not described yet.
- **New** `ConditionNode.setMatchMode`: not described yet.

**New** `src/main/java/com/ruleengine/model/GroupMatchMode.java` (serves `EVAL-GROUPS:AC-003`, `EVAL-GROUPS:REQ-001`, `EVAL-GROUPS:REQ-003`)

- No function was added, changed or removed; other lines changed.

Removed: nothing.

## 5. How it was tested

**New** `src/test/java/com/ruleengine/EvaluationGroupTest.java` (covers `EVAL-GROUPS:AC-001`, `EVAL-GROUPS:AC-002`, `EVAL-GROUPS:AC-003`)

- New test "anyMatchesWhenSingleRowSatisfiesAllPredicates", covers `EVAL-GROUPS:AC-001`
- New test "anyDoesNotMatchWhenPredicatesOnlyMatchAcrossDifferentRows", covers `EVAL-GROUPS:AC-001`
- New test "rowRelativeScopingDoesNotLeakOuterFields", covers `EVAL-GROUPS:AC-001`
- New test "allAndNoneQuantifiersAcrossRows", covers `EVAL-GROUPS:AC-002`
- New test "emptyNullAndMissingCollectionFollowsQuantifierGuard", covers `EVAL-GROUPS:AC-002`
- New test "invalidGroupGrammarAndMalformedRowDataThrowValidationException", covers `EVAL-GROUPS:AC-002`
- New test "defaultMatchModeIsAnyWhenOmitted", covers `EVAL-GROUPS:AC-003`

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `EVAL-GROUPS:AC-001`, `EVAL-GROUPS:AC-002`, `EVAL-GROUPS:AC-003`)

- New test "evaluationGroupMatchesRowWiseViaApi", covers `EVAL-GROUPS:AC-001`, `EVAL-GROUPS:AC-003`
- New test "evaluationGroupAllNoneEmptyAndInvalidReturnExpectedResponses", covers `EVAL-GROUPS:AC-002`, `EVAL-GROUPS:AC-003`

SFlow ran them on the delivered code (Build & review version 1): 14 passed.

### Bugs caught during mutation testing

Build & review version 1: 7/7 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:143` — Negate Java guard 'if (node.isGroupNode())' (caught by `EvaluationGroupTest.anyMatchesWhenSingleRowSatisfiesAllPredicates`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:162` — Invert equality '==' to '!=' (caught by `EvaluationGroupTest.anyMatchesWhenSingleRowSatisfiesAllPredicates`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/RuleValidator.java:59` — Invert equality '!=' to '==' (caught by `EvaluationGroupTest.anyMatchesWhenSingleRowSatisfiesAllPredicates`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/RuleValidator.java:84` — Invert equality '==' to '!=' (caught by `EvaluationGroupTest.anyMatchesWhenSingleRowSatisfiesAllPredicates`)
- Caught `M-006` at `src/main/java/com/ruleengine/model/ConditionNode.java:57` — Remove Java statement 'node.setGroup(group);' (caught by `EvaluationGroupTest.anyMatchesWhenSingleRowSatisfiesAllPredicates`)
- Caught `M-007` at `src/main/java/com/ruleengine/model/ConditionNode.java:93` — Invert equality '!=' to '==' (caught by `EvaluationGroupTest.anyMatchesWhenSingleRowSatisfiesAllPredicates`)
- Caught `M-008` at `src/main/java/com/ruleengine/model/ConditionNode.java:99` — Invert equality '!=' to '==' (caught by `EvaluationGroupTest.emptyNullAndMissingCollectionFollowsQuantifierGuard`)

## Flags to review

- Build & review version 1: EVAL-GROUPS:AC-001: 4 tests prove it; 3 assert; 'src/test/java/com/ruleengine/RuleEngineApiTest.java' asserts nothing. Make it assert the behaviour EVAL-GROUPS:AC-001 states.
- Build & review version 1: EVAL-GROUPS:AC-002: 4 tests prove it; 3 assert; 'src/test/java/com/ruleengine/RuleEngineApiTest.java' asserts nothing. Make it assert the behaviour EVAL-GROUPS:AC-002 states.
- Build & review version 1: EVAL-GROUPS:AC-003: 3 tests prove it; 1 asserts; 'src/test/java/com/ruleengine/RuleEngineApiTest.java', 'src/test/java/com/ruleengine/RuleEngineApiTest.java' assert nothing. Make it assert the behaviour EVAL-GROUPS:AC-003 states.
- Build & review version 1: 1 changed test asserts nothing or only a literal (first: src/test/java/com/ruleengine/RuleEngineApiTest.java:1). Add assertions on the behaviour.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
