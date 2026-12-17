# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-17-2`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `cb73e22c62cfed4eac97d76b682e24a536904f205691cac91b2d76613b4078df`

## Summary from “Agent brief”

Implement evaluation groups as a rule-grammar extension and HTTP batch-evaluation capability. The code will add a row-list data shape with primary-key metadata, evaluate each row through the existing `RuleEvaluator`, preserve independent outcomes and metadata, and add Maven functional tests for match, no-match, boundary, and metadata cases.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-17-2:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A row with balance 101 and active status matches; balance 100 or inactive status does not. |
| `DEC-17-2:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Balance 100 and inactive status produce normal no-match outcomes rather than failures. |
| `DEC-17-2:AC-003` | `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Rows retain distinct customer ID and account number metadata and independent matched flags. |
| `DEC-17-2:AC-004` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven runs functional HTTP cases for matching, no-match, boundary, and metadata behavior. |
| `DEC-17-2:REQ-001` | `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | The grammar accepts an evaluation-group construct and the HTTP endpoint accepts and evaluates it. |
| `DEC-17-2:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A mixed group returns separate outcomes for matching and non-matching rows. |
| `DEC-17-2:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Customer ID and account number remain in each row's response metadata. |
| `DEC-17-2:REQ-004` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | The Maven test suite directly exercises the rule grammar and grouped HTTP behavior. |

## Risks and rollback

- Risk: A grouped response could accidentally apply one row outcome to the whole group. Detection: mixed-row functional tests assert independent matched flags. Rollback: retain the existing batch evaluator and expose the new endpoint only after the grouped tests pass.
- Risk: Strict balance boundary could regress to greater-than-or-equal. Detection: exact tests for 100 and 101. Rollback: remove or disable the grouped grammar endpoint while retaining existing rule behavior.
- Risk: Metadata could be lost or copied across rows. Detection: two rows with the same customer ID and distinct account numbers assert separate metadata. Rollback: revert the grouped response model and keep customer/account fields outside public model changes.
