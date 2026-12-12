# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `eval-groups`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `fd542a6cd0d15a01ddca331843ee1eb00baf4569539787acada84543cd215f99`

## Summary from “Agent brief”

Add **evaluation group** support to `ConditionNode`, `RuleValidator`, and `RuleEvaluator` so rules can evaluate a list of row/tuple objects (e.g., `accounts: [{id, balance, status}]`) row-by-row using `group`, `matchMode` (`ALL`, `ANY`, `NONE`, defaulting to `ANY`), and `conditions` with row-relative field resolution.

- **Affected surfaces:** `GroupMatchMode` (new enum), `ConditionNode` (group fields & factory), `RuleValidator` (group grammar & depth validation), `RuleEvaluator` (row-wise collection resolution, quantifier evaluation, error handling, summary `ConditionTrace`), plus unit and MockMvc functional tests.
- **Proof strategy:** JUnit 5 unit tests in `src/test/java/com/ruleengine/EvaluationGroupTest.java` and Spring Boot MockMvc functional tests in `src/test/java/com/ruleengine/RuleEngineApiTest.java` executed via `mvn test`.
- **Principal risks:** Accidental mixing of group/leaf/logical properties on `ConditionNode`, vacuous-truth confusion on empty `ALL` collections, and non-map elements in runtime `group` data.

## Test strategy

Every approved clause is verified by JUnit 5 unit tests and Spring Boot MockMvc functional tests run via `mvn test`:

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVAL-GROUPS:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Returns `matched=true` when one account row satisfies `balance > 100` and `status == "ACTIVE"`, and `matched=false` when predicates only match across separate rows. |
| `EVAL-GROUPS:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Returns expected booleans for `ALL`/`ANY`/`NONE`, `ANY=false`/`ALL=false`/`NONE=true` on empty/null, and HTTP 400 / `RuleValidationException` on malformed group data. |
| `EVAL-GROUPS:AC-003` | `src/main/java/com/ruleengine/model/ConditionNode.java` `src/main/java/com/ruleengine/model/GroupMatchMode.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | `mvn test` passes unit and MockMvc functional tests covering the evaluation-group rule grammar. |
| `EVAL-GROUPS:REQ-001` | `src/main/java/com/ruleengine/model/GroupMatchMode.java` `src/main/java/com/ruleengine/model/ConditionNode.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | new | `RuleValidator` accepts valid evaluation-group nodes and rejects mixed `group`/`logic`/`field` nodes or empty `conditions`. |
| `EVAL-GROUPS:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | `RuleEvaluator` evaluates each row map independently using row-relative field resolution only. |
| `EVAL-GROUPS:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | `ANY`, `ALL`, and `NONE` quantifiers evaluate according to row match counts across non-empty row lists. |
| `EVAL-GROUPS:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Missing/null/empty collections return `ANY=false`, `ALL=false`, `NONE=true`; non-list or non-map row elements throw `RuleValidationException`. |
| `EVAL-GROUPS:REQ-005` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | `EvaluationResponse` returns standard boolean `matched`, resolves `onMatch`/`onNoMatch` templates, and emits a summary `ConditionTrace` when `includeTrace=true`. |

## Risks and rollback

- **Risk:** Existing `ConditionNode` deserialization or `RuleValidator` checks could misclassify a group node as an invalid leaf/logical node. **Detection:** Existing `RuleEngineApiTest` suite and new `EvaluationGroupTest` cases in `mvn test`. **Rollback:** Revert the commits touching `GroupMatchMode`, `ConditionNode`, `RuleValidator`, and `RuleEvaluator`.
- **Risk:** Outer-scope field leakage or silent ignoring of non-map elements in `group` data. **Detection:** Explicit negative tests in `EvaluationGroupTest` asserting `matched=false` when outer fields are referenced and `RuleValidationException` on non-map elements. **Rollback:** Revert `RuleEvaluator` evaluation-group helper methods.
