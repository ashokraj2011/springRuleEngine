# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-2`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `3ca5f5a18eea8acc2586206f0cd465286d408e932d206cdd2a4b77a780ecc8ac`

## Summary from “Agent brief”

Extend the existing `POST /api/evaluate` contract without removing legacy map evaluation. Add a grouped request shape containing a namespace/entity JSON array and explicitly configured grouping-key names, return ordered grouped results with key metadata and a boolean match, and validate malformed or incomplete grouped input before evaluation. Keep the supported grammar to field comparisons joined by `AND`. Implement the grouping boundary in the existing rule-evaluation service/engine, then prove it through the existing Maven/Surefire MockMvc suite, including exact threshold and status outcomes, ordering/determinism, empty input, and invalid-input rejection.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVALUATION-GROUPS-2:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven/Surefire functional tests exercise valid grouped rows, empty input, invalid input, and the supported comparison grammar. |
| `EVALUATION-GROUPS-2:REQ-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResult.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A grouped request returns one boolean result per input row with every configured grouping key retained in metadata. |
| `EVALUATION-GROUPS-2:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Results preserve input order and two identical requests produce equal ordered results. |
| `EVALUATION-GROUPS-2:REQ-003` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Empty arrays return empty results; malformed JSON, missing keys/fields, and wrong types return clear validation failures. |

## Risks and rollback

- **Risk:** Changing request/response model types could break existing legacy clients. Detect it with the existing API tests and retain legacy map fields/serialization; rollback by reverting only the grouped model and dispatch additions while leaving the prior evaluation path intact.
- **Risk:** Grouped validation could diverge from existing rule validation or comparison semantics. Detect it with shared helper usage plus boundary and grammar tests; rollback the grouped dispatch/evaluator method without altering existing helpers.
- **Risk:** A malformed grouped request could be mistaken for a legacy request. Detect it with explicit request-shape validation and invalid-input tests; rollback by disabling grouped dispatch while preserving legacy `/api/evaluate`.
