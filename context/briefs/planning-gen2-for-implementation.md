# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `story-2`
- Producer: `planning` generation 2
- Consumer: `implementation`
- Source: `docs/stories/story-2/planning/plan.md`
- Source SHA-256: `d9f1a8b7d3024fbc15948d16154070f63e078511a8587651007f43505395dd9a`

## Summary from “Agent brief”

The approved specification requires `cos(x)` to return the standard cosine of a radian input and requires a focused unit test. The repository currently evaluates JSON field/operator/value predicates and has no expression-function surface. UPI-001 has been raised against `STORY-2:REQ-001`; do not implement until the specification authority resolves the interface conflict. If the resolution authorizes an expression function, implement it in the evaluator and prove its numeric result with unit tests.

## Test strategy

Test both clauses with a focused unit test in the resolved function-evaluation surface. The source and test paths below are candidates only; UPI-001 must settle the actual interface before implementation begins.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `STORY-2:AC-001` | `src/main/java/com/ruleengine/engine/CosFunction.java` | `src/test/java/com/ruleengine/engine/CosFunctionTest.java` | new | A unit test verifies that evaluating `cos(x)` for a radian input returns the standard cosine result. |
| `STORY-2:REQ-001` | `src/main/java/com/ruleengine/engine/CosFunction.java` | `src/test/java/com/ruleengine/engine/CosFunctionTest.java` | new | The authorized rule-expression interface evaluates `cos(x)` in radians to the standard cosine value. |

## Risks and rollback

The current repository has no function-call expression mechanism: `ConditionNode` represents a JSON predicate, `ComparisonOperator` selects boolean comparisons, and `RuleEvaluator` returns match outcomes. The approved specification also excludes expression syntax changes. UPI-001 must resolve this mismatch before code is written; otherwise the proposed files and tests are not implementable within the approved contract. After resolution, verify numeric results with unit tests and revert the isolated function integration if it changes existing predicate behavior.
