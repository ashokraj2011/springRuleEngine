# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `gx-story`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `76958284acb5174d09bbe46a6ca2ee539cdaf42ecd3fb1886316b807ef26b9c6`

## Summary from “Agent brief”

Plan a row-wise extension of the existing Spring rule engine batch contracts. Preserve the existing rule grammar and evaluator, represent each input tuple with named primary-key metadata, evaluate each tuple independently through `RuleEvaluator`, and return one result associated with that tuple's metadata. Add Maven functional coverage to `RuleEngineApiTest` for a satisfying row, a non-satisfying row, and metadata-preserving results. No UI, database migration, security model, or new public endpoint is planned.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `GX-STORY:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven executes functional tests using the existing rule grammar for independently evaluated account tuples. |
| `GX-STORY:AC-002` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Tests observe one satisfied row, one unsatisfied row, and each result associated with the matching primary-key metadata. |
| `GX-STORY:AC-003` | `.sflow-state/artifacts/evidence/gx-story/ac-003.txt` | verification: GX-STORY:AC-003 | evidence | An inspection witness confirms no UI, endpoint, database, migration, security, or deployment change is added beyond the existing batch contract. |
| `GX-STORY:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The batch path produces one independent evaluation outcome for each ordered tuple. |
| `GX-STORY:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A row matches only for status active and balance greater than 100. |
| `GX-STORY:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each returned result retains the submitted row's named primary-key metadata. |
| `GX-STORY:REQ-004` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Supplied primary-key field names define metadata for the evaluation context and are present on each row. |
| `GX-STORY:REQ-005` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Replacing or changing one tuple does not alter the independent evaluation result of another tuple. |
| `GX-STORY:REQ-006` | `.sflow-state/artifacts/evidence/gx-story/ac-003.txt` | verification: GX-STORY:AC-003 | evidence | Inspection witness confirms the plan introduces no unstated NFR, UI, or infrastructure obligation. |

## Risks and rollback

- **Risk:** Extending batch request classes could accidentally alter existing batch behavior. **Detection:** existing and new `RuleEngineApiTest` Maven cases. **Rollback:** remove the row iteration adapter and restore the existing batch contract; no migration or persisted data exists.
- **Risk:** Configurable primary-key field names could be confused with rule field paths. **Detection:** functional tests with different named key fields. **Rollback:** keep metadata merge isolated and do not reinterpret key names as rule fields.
- **Risk:** Missing values or malformed rows have unspecified behavior. **Detection:** no such behavior is claimed until a clarified contract exists. **Rollback:** reuse existing missing-field/comparison behavior and defer new error semantics rather than inventing an API contract.
