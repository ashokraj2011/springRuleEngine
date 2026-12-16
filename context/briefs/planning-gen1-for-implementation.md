# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-16-2`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `03882223931726a3f8eee2de874b8fb70c1c5064b4abdef261fd163d87369e6f`

## Summary from “Agent brief”

Extend the existing `/api/evaluate/batch` contract to accept ordered evaluation rows while
preserving its existing rule-list behavior for current callers. Add row/key metadata to the
batch request and response models, route each row through the existing `RuleEvaluator`
grammar and validation path, and retain row order. Prove the change with focused API
functional cases plus the full Maven test suite. Main risks are backward compatibility of
the JSON contract and preserving rule validation semantics while adding row validation.

## Test strategy

Each approved clause is proved through the existing Spring MockMvc API test and the full
Maven Surefire run. Product paths and test paths are kept separate below; no visual or
inspection proof is required.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-16-2:AC-001` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Maven and functional tests pass for the row-wise composite-key example using the existing rule grammar. |
| `DEC-16-2:AC-002` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Functional assertions demonstrate grammar evaluation, row-wise outcomes, configurable key metadata, and preserved input order. |
| `DEC-16-2:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each valid ordered row is evaluated independently with the existing grammar, including the balance/status expression. |
| `DEC-16-2:REQ-002` | `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Result sequence order matches input order and each result exposes configured key values. |
| `DEC-16-2:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Missing keys/attributes, malformed rows, and invalid expressions produce a validation failure rather than a successful result. |

## Risks and rollback

The main risk is breaking existing `/api/evaluate/batch` payloads while adding ordered rows;
compatibility tests retain the current rule-list/data shape and the new shape is validated
separately. A second risk is changing evaluation semantics when rows are iterated; API
assertions cover the strict balance boundary, active/inactive outcomes, metadata, and order.
If validation or compatibility fails, revert the model/controller/evaluator changes together;
no persistence migration or irreversible deployment step is planned.
