# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-5`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `eb7c35d853314ebbba843d95c8212adb334a3598a52b0ff5b1d2c5b62573cf20`

## Summary from “Agent brief”

Add an additive `POST /api/evaluate/group` endpoint that accepts one existing JSON `RuleDefinition` and ordered `rows`, then returns `{"results":[...Boolean values...]}` in the same order. Keep current evaluation endpoints unchanged. Reuse `RuleService` and `RuleEvaluator` so each row is evaluated independently; add request/response models and Maven API tests for matching, non-matching, ordering, and empty rows. The primary risk is in-memory cost proportional to submitted row count; no new limit is specified.

## Test strategy

Use Maven Surefire's existing JUnit 5 suite and the API test file. Functional cases assert a true result only when both predicates hold, false results for each failed predicate, preservation of row order, and an empty result for empty input. The independent check targets the service method that performs the ordered mapping. The inspection proof for `REQ-003` checks the same test source against `AC-001`; no test execution is retained yet.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVALUATION-GROUPS-5:AC-001` | `src/main/java/com/ruleengine/api/RuleController.java` `src/main/java/com/ruleengine/service/RuleService.java` `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The Maven test suite passes; functional tests assert true only for balance > 100 and active status, false when either condition fails, ordered results, and empty rows. |
| `EVALUATION-GROUPS-5:REQ-001` | `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each row is evaluated by the existing rule evaluator; matched is true exactly when balance > 100 and status is active. |
| `EVALUATION-GROUPS-5:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java` `src/main/java/com/ruleengine/service/RuleService.java` `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Response contains one Boolean per input row in input order; an empty rows list returns an empty results list. |
| `EVALUATION-GROUPS-5:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Inspection confirms the Maven functional test uses the existing JSON rule structure and checks the account-row outcomes. |

## Risks and rollback

 - **Risk:** Request and response memory use grows with submitted row count; no row limit or performance target is specified. Keep mapping linear and do not retain intermediate row data or add an arbitrary limit. Existing Maven tests verify behavior; production resource impact is not established by this plan.
 - **Validation/security:** The new route accepts caller-provided rules and row data. Apply existing request/rule validation and do not persist submitted rows or rules. Invalid input handling remains consistent with existing API behavior; no new error wording is introduced.
 - **Compatibility:** The additive route leaves `/api/evaluate` and `/api/evaluate/batch` request and response contracts unchanged.
 - **Rollback:** Remove the new mapping, service method, and group request/response models. No persisted data or schema migration needs reversal.
