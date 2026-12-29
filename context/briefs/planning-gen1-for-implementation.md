# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `pre-filter`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `3084c038832fbab70576b26806459435ec5ef2cf1c640aeb863e4cab068bc0f4`

## Summary from “Agent brief”

Add a pre-filter configuration to the ad-hoc `EvaluationRequest`, read collection items from `data.items`, sort and select them, then evaluate the rule against only the selected items. The implementation reuses the existing Spring MVC and service/evaluator flow, adds stable Java sorting and explicit boundary validation, and proves behavior with unit and API tests.

## Test strategy

All verification uses Maven/JUnit and inherits the Specification's test methods. Unit tests prove sorting and boundary logic; API tests prove that selected items reach rule evaluation.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `PRE-FILTER:AC-001` | - | `src/test/java/com/ruleengine/PreFilterTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Unit and API tests observe ascending/descending first/last selection, ties, missing values, negative limits, and integration |
| `PRE-FILTER:AC-002` | - | `src/test/java/com/ruleengine/PreFilterTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | N zero produces an empty subset and rule evaluation receives no item |
| `PRE-FILTER:REQ-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/PreFilter.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | The existing evaluation endpoint accepts pre-filter configuration and applies it before evaluation |
| `PRE-FILTER:REQ-002` | `src/main/java/com/ruleengine/engine/PreFilter.java` | `src/test/java/com/ruleengine/PreFilterTest.java` | modified | The helper returns the configured first or last N items in sort order |
| `PRE-FILTER:REQ-003` | `src/main/java/com/ruleengine/engine/PreFilter.java` | `src/test/java/com/ruleengine/PreFilterTest.java` | modified | Equal values remain in input order and missing values sort after present values |
| `PRE-FILTER:REQ-004` | `src/main/java/com/ruleengine/model/PreFilter.java`, `src/main/java/com/ruleengine/engine/PreFilter.java` | `src/test/java/com/ruleengine/PreFilterTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Negative N is rejected before rule evaluation starts |

## Risks and rollback

The main risks are comparator failures on mixed value types, unstable ties, applying pre-filtering outside `data.items`, and accidentally evaluating the original collection. Tests detect each risk through exact unit/API assertions. Rollback is a revert of the new model/helper and request/service wiring; existing `/api/evaluate` behavior remains available when no pre-filter is configured.
