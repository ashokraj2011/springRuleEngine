# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-20-2`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `04eb401459c271ac07941767a8fee0dc0b63a09d4c75039056b7e6a65421225e`

## Summary from “Agent brief”

The implementation will extend the existing Spring rule model and evaluator so nested rule terms can carry namespace and evaluation-group metadata. It will evaluate each namespace array element as an independent row, group terms by evaluation group, apply AND semantics, skip incomplete rows, and return per-row primary-key and boolean results. Unit and functional Maven tests will prove matching, non-matching, missing-field, key, and numeric-boundary behavior. The principal risks are preserving existing flat rule grammar behavior and defining stable result properties for primary keys and booleans.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-20-2:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ConditionNode.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | A row that matches every term in one evaluation group returns true; a row missing or failing any term returns false. |
| `DEC-20-2:AC-002` | `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | A mixed accounts array produces one entry per evaluated row with separate primary-key and boolean values. |
| `DEC-20-2:AC-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | A row missing a required field produces no true result entry. |
| `DEC-20-2:AC-004` | `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Account key values remain tied to each account namespace row and accounts are not merged with customers. |
| `DEC-20-2:AC-005` | - | `src/test/java/com/ruleengine/EvaluationGroupTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven unit and functional tests execute the nested rule grammar across matching, non-matching, missing-field, and key scenarios. |
| `DEC-20-2:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Namespace arrays are iterated by row rather than evaluated as a single flattened object. |
| `DEC-20-2:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Terms sharing an evaluation group use AND semantics. |
| `DEC-20-2:REQ-003` | `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Every evaluated row emits its primary-key values and boolean in the result collection. |
| `DEC-20-2:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Missing required fields cause row skip behavior. |
| `DEC-20-2:REQ-005` | `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Namespace-local keys are used without implicit cross-namespace merging. |
| `DEC-20-2:REQ-006` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing flat rule and API behavior remains covered while nested evaluation groups are added. |

## Risks and rollback

- **Nested grammar incompatibility:** JSON deserialization or validation may reject existing rule shapes. Detection is a failed Maven test or a 400 response for an existing valid rule. Roll back by retaining the flat `field` branch and making nested metadata additive.
- **Key metadata mismatch:** Missing or misspelled keys can leave rows without primary-key values. Detection is unit assertions for key arrays and missing-key rows. Roll back by not emitting key values while preserving the row boolean until key handling is corrected.
- **Numeric boundary error:** Strict greater-than predicates may include or exclude the boundary incorrectly. Detection is unit tests for balance 100 and 101. Roll back to the existing numeric comparator while retaining the row grouping implementation.
- **Existing behavior regression:** Evaluator changes may alter flat-rule traces or output. Detection is `src/test/java/com/ruleengine/RuleEngineApiTest.java`. Roll back only the row-evaluation branch and keep existing evaluate behavior as the fallback.
