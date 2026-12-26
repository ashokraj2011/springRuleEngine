# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-27`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `e055d1a93050514fb99dbe5f42aaef6f28ccd6ff0821acc011912ee3d650df95`

## Summary from “Agent brief”

Extend the existing `POST /api/evaluate` contract rather than adding an endpoint. Preserve legacy single-record evaluation, add backward-compatible grouped rule metadata and a row-result collection carrying each matching row's key tuple, and centralize row identity validation before predicates run. The implementation is expected in the model, evaluator, resolver/validator, controller serialization path, and existing API test suite. Proof is `mvn test`, with focused functional cases for matching, non-matching, nested supported fields, exact numeric boundaries, malformed metadata, duplicate keys, and empty arrays. Main risks are response compatibility, row identity leakage, and the existing `FieldResolver`/`ValueComparator` complexity.

## Test strategy

Each approved clause is proved with the existing JUnit 5 MockMvc test file. Product paths are separated from test paths in the table, and all rows use the approved clause IDs. The functional matrix covers two or more records, a mixed match/non-match result, nested `balances.total`, balance 100 and 101 boundaries, inactive status, malformed rule metadata, missing and duplicate keys, unsupported paths, empty arrays, and legacy non-grouped requests. Final evidence is the governed Maven test result.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-27:AC-001` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing `/api/evaluate` returns matching grouped row results for multiple records, preserves each key tuple, resolves supported nested fields, and leaves non-matching rows out. |
| `DEC-27:AC-002` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing validation/error response is observed for malformed rules, absent or duplicate group/key metadata, unsupported paths, and empty arrays are deterministic. |
| `DEC-27:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every grouped term is evaluated against the same row and only rows satisfying the complete group are returned with key metadata. |
| `DEC-27:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Key tuples are preserved, supported nested paths resolve, unsupported paths fail, and existing non-grouped tests remain green. |
| `DEC-27:REQ-003` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Invalid grouped input is rejected or represented using the existing error path and never silently succeeds. |

## Risks and rollback

Risks: adding grouped fields to the existing condition model could change JSON compatibility; preserve the current string-field path and keep all existing API tests green. Evaluating a row with another row's values could produce false matches; validate row identity and assert mixed-row cases. Duplicate or missing keys could be silently accepted; validate before predicates and assert the existing error response. Nested resolver changes could affect wildcard behavior; retain the current resolver tests and add only supported grouped paths. Rollback is a source revert of the model/evaluator/response/test changes; no persisted data or schema migration is introduced.
