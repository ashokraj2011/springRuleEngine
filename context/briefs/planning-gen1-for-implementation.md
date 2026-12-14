# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-14-1`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `73e3d203d2700ee1ed51c7210b2a84b93d18ead1cfbfe82961c332a0977fb314`

## Summary from “Agent brief”

Add a deterministic row-wise group evaluation boundary to the existing Java rule engine. It will reuse `RuleDefinition` and `RuleEvaluator` condition evaluation for each account row, then combine the per-row results with Boolean OR semantics. Maven/JUnit tests in the existing Spring test class will prove matching, non-matching, and empty groups. The principal risk is accidentally losing row association or changing existing single-row evaluation behavior.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-14-1:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | At least one matching row yields true; no match and an empty group yield false. |
| `DEC-14-1:AC-002` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven executes functional cases for matching, non-matching, and empty groups. |
| `DEC-14-1:BEH-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A row matches only when balance is greater than 100 and status is active. |
| `DEC-14-1:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every supplied row is evaluated independently with the existing rule grammar. |
| `DEC-14-1:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | The group result is the Boolean OR of per-row matches. |
| `DEC-14-1:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven test results verify the row-wise grammar behavior. |

## Risks and rollback

- **Pairwise row association lost:** A row may be evaluated against values from different accounts if projection lists are combined. Detection: mixed-account property tests will fail. Rollback: restore the existing `RuleEvaluator.evaluate` path and remove only the group method.
- **Existing single-row behavior regressed:** Detection: existing `RuleEngineApiTest` cases fail. Rollback: revert the evaluator changes because the group boundary must not alter `evaluate`.
