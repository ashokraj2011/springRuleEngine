# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `yxz`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `93267aa7bd735490907205f5f7ccb150942043a047e304d28ad64e502efa30e2`

## Summary from “Agent brief”

Add grouped evaluation behind the existing Java rule-engine service/evaluator
without adding an endpoint or CLI. Preserve the current single-group
`EvaluationResponse` behavior, parse the approved field metadata while retaining
legacy field strings, group namespace-array rows by `metadata.primaryKey`, and
return the existing `EvaluationResponse` model once per group from the
library/service path. Reject missing or duplicate keys with the existing
validation-error mechanism. Prove the change with grammar-oriented functional
tests and the existing Maven test/build commands.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `YXZ:AC-001` | - | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | test-only | Grammar fixtures assert matching/non-matching groups, nested fields, multiple groups, and missing/duplicate-key validation. |
| `YXZ:AC-002` | - | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Existing Maven test and build commands pass, including grouped behavior and legacy API regression. |
| `YXZ:AC-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Existing route contract remains covered and no new controller/CLI surface is introduced; implementation inspection confirms only existing service/library paths changed. |
| `YXZ:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Terms in one evaluation group read values from one `metadata.primaryKey` group and never combine rows. |
| `YXZ:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/FieldReference.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Object field metadata, namespace arrays, and nested `balances.total` are parsed and evaluated; legacy string fields still work. |
| `YXZ:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Valid input returns one existing `EvaluationResponse` for each group, preserving match and non-match outcomes. |
| `YXZ:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Missing or duplicate `metadata.primaryKey` produces the existing explicit validation error and no successful group result. |
| `YXZ:REQ-005` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ConditionNode.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Equality, greater-than, nested lookup, and exact boundary behavior retain existing semantics. |

## Risks and rollback

- **Response/model compatibility:** adding fields or changing constructors can
  break existing callers. Keep the existing `evaluate` signature and response
  fields intact, use a separate grouped method returning the existing model,
  and let the API regression test detect accidental shape changes. Roll back
  the grouped method and structured-field additions if the legacy suite fails.
- **Input-shape ambiguity:** field metadata and row keys are new input forms.
  Centralize normalization and reject malformed values explicitly rather than
  silently falling back to another row. Roll back only the new parsing path if
  legacy string rules fail.
- **Cross-group contamination:** shared mutable maps or reused traces could
  leak values between groups. Construct a row-scoped view per group and assert
  mixed matching/non-matching fixtures. Roll back the grouping helper if the
  isolation property fails.
- **Numeric boundary regression:** comparator behavior is complex in the
  existing code. Preserve `ValueComparator` semantics and test exactly
  `10000` versus a value above it before considering the plan complete.
