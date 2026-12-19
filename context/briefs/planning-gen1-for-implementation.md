# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `x99`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `53bdd2eacc16514e8c3051b4d00897b95beb3c0d88cffd56c413bff43fd5a72b`

## Summary from “Agent brief”

Extend the existing batch evaluation request and service path with namespace-array row evaluation and configurable primary-key metadata. The implementation will validate namespace data, evaluate each row independently through the existing rule evaluator, and return per-row pass/fail results identified by primary-key metadata. Maven functional tests will cover the exact balance boundary, inactive status, multiple rows, empty arrays, and invalid metadata.

## Test strategy

Each approved clause is proved by the Maven functional test witness below, with exact product and test paths.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `X99:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Balance 100 fails and balance 101 with active status passes. |
| `X99:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | One pass/fail result is returned for every namespace row. |
| `X99:AC-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Empty namespace arrays produce no row results. |
| `X99:AC-004` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Missing primary-key metadata or rule attributes return HTTP 400 validation failure and no partial results. |
| `X99:REQ-001` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Namespace rows carry configurable metadata and row-level rule attributes. |
| `X99:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every row is evaluated independently with AND conditions. |
| `X99:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each valid row has a pass/fail result identified by primary-key metadata. |
| `X99:REQ-004` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Invalid namespace input fails validation without partial results. |
| `X99:REQ-005` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven functional tests prove AND, status, boundary, empty, and invalid-metadata behavior. |

## Risks and rollback

Adding namespace iteration could change existing batch semantics or reject valid legacy data. Detect this through the existing and new Maven API tests, including the existing `/api/evaluate/batch` cases. Roll back by restoring the previous request models and evaluator path while retaining no namespace-specific state.
