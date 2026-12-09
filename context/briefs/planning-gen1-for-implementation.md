# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `opus`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `docs/stories/opus/planning/plan.md`
- Source SHA-256: `a999277bf3045cb33238d810ef7baecf6b41e876f26f6605e93209a198604871`

## Summary from “Agent brief”

Implement `COS` in the existing comparison-operator model as a numeric transformation operator. The rule executor will apply `Math.cos` to a numeric radian field value, compare the computed numeric result with the rule's expected value using the existing numeric comparator, and propagate invalid or missing input failures through the existing evaluation path. Add unit coverage in `src/test/java/com/ruleengine/RuleEngineApiTest.java`; expose the operator through `RuleService.listOperators()` because `ComparisonOperator.values()` feeds that API. Preserve existing leaf-rule JSON, validation, tracing, and permissions.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `OPUS:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | `/api/operators` lists `COS`, and a leaf rule can deserialize and evaluate `operator:"COS"`. |
| `OPUS:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A numeric radian field is transformed with `Math.cos` and compared numerically to the expected value. |
| `OPUS:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Unit tests cover a representative numeric radian, `0`, and invalid inputs. |
| `OPUS:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A representative numeric radian produces the expected cosine match; `cos(0)` returns the numeric value `1` internally. |
| `OPUS:AC-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Missing or non-numeric COS inputs return the existing evaluation error and do not match numerically. |

## Risks and rollback

- **Numeric conversion:** JSON numbers or numeric strings may have different precision. Detect with `ValueComparator.toBigDecimal`-compatible conversion and reject non-numeric values consistently. Roll back by removing the enum switch branch and associated tests.
- **Missing fields:** COS must not produce a misleading match on a missing field. Return a validation/evaluation failure under the existing missing-field convention. Roll back at the evaluator branch only.
- **Unexpected radians/degrees:** Inputs are radians-only by specification. Do not add degree conversion. Detect degree assumptions in tests and reject that behavior.
- **Scope drift:** Avoid introducing standalone expression parsing or alternate function names. Reconciliation will remove unplanned expression surfaces.
