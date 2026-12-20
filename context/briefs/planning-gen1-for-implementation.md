# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-20-1`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `d8e26f4c95cfbe5405ce3be84c570a671adace092eb027431d1129bc7734f166`

## Summary from “Agent brief”

Add a dedicated `POST /api/evaluate/group` endpoint for evaluating one existing JSON `RuleDefinition` against every row in one namespace. Rows separate arbitrary identifying `metadata` from rule-evaluated `attributes`; each result includes its input metadata and boolean `matched` outcome. Reuse existing rule validation and evaluation without changing the existing single-rule or multi-rule endpoint contracts. Verify with Maven/MockMvc functional tests, including the strict balance threshold and row association.

## Test strategy

Run `mvn test` (Maven Surefire). The MockMvc functional test sends a JSON rule with an `ALL` group containing `GREATER_THAN` and `EQUALS` leaves, then checks one result per input row, `matched` values, and unchanged metadata. Include balance 100 with active status (false), 101 with active status (true), and 101 with inactive status (false). The same functional test provides Maven-suite coverage for AC-001 and grammar-based functional coverage for AC-002; these are planned checks, not evidence that they have passed.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-20-1:AC-001` | - | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | test-only | Maven tests cover row-wise evaluation outcomes. |
| `DEC-20-1:AC-002` | - | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | test-only | Functional HTTP test evaluates multiple rows using the JSON grammar and asserts boolean results. |
| `DEC-20-1:REQ-001` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | new | The endpoint returns one independent boolean outcome per input row. |
| `DEC-20-1:REQ-002` | `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | new | Each result carries the corresponding input metadata; key names are not hard-coded. |
| `DEC-20-1:REQ-003` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/ComparisonOperator.java`, `src/main/java/com/ruleengine/model/LogicalOperator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | existing | Existing JSON grammar expresses the conjunction and comparisons used by the account example. |

## Risks and rollback

- **Regression risk:** changing `/api/evaluate` or `/api/evaluate/batch` could break clients. Use a separate route and leave their request/response types unchanged; run the full Maven suite.
- **Data-contract risk:** flattening metadata into attributes could make key fields affect rule matching or lose row identity. Keep both maps separate and assert metadata passthrough with per-row outcomes.
- **Grammar risk:** using unsupported operators could diverge from established behavior. Reuse existing `ConditionNode` grammar and verify it through the new endpoint.
- **Rollback:** remove the new route, service operation, and group request/result models together; retain existing endpoints and storage. No database or configuration migration is planned.
