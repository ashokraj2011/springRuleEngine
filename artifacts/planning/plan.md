# Implementation plan — evaluation-groups-5

## Agent brief

Add an additive `POST /api/evaluate/group` endpoint that accepts one existing JSON `RuleDefinition` and ordered `rows`, then returns `{"results":[...Boolean values...]}` in the same order. Keep current evaluation endpoints unchanged. Reuse `RuleService` and `RuleEvaluator` so each row is evaluated independently; add request/response models and Maven API tests for matching, non-matching, ordering, and empty rows. The primary risk is in-memory cost proportional to submitted row count; no new limit is specified.

## Approach

The existing `/api/evaluate` accepts one rule and one `Map<String,Object>`; `/api/evaluate/batch` accepts several rules against one data map. The recorded planning clarification selects a separate group endpoint to preserve both contracts. Add `GroupEvaluationRequest` (`rule`, `rows`) and `GroupEvaluationResponse` (`results`), with a required, valid rule and a required rows list that may be empty. `RuleService.evaluateGroup` iterates rows in request order, delegates each row to the existing `RuleEvaluator.evaluate`, and collects each response's `matched` value. The controller exposes the endpoint under `/api`; existing rule validation and error mapping remain in use. No persistence, rule-language, authentication, or configuration change is planned.

## Affected surfaces

The change is limited to the HTTP API, request/response models, service delegation, and API functional tests. Existing `RuleEvaluator.evaluate` and `RuleValidator` are reused, not modified.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/api/RuleController.java` | Add `POST /api/evaluate/group` accepting a validated group request. | [EVALUATION-GROUPS-5:REQ-001], [EVALUATION-GROUPS-5:REQ-002] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Evaluate each row via the existing evaluator and collect ordered Boolean matches. | [EVALUATION-GROUPS-5:REQ-001], [EVALUATION-GROUPS-5:REQ-002] |
| `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` | Define the rule and required rows list; permit an empty list. | [EVALUATION-GROUPS-5:REQ-002] |
| `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | Return the Boolean results list in input order. | [EVALUATION-GROUPS-5:REQ-002] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Exercise the new endpoint and its result behavior through MockMvc. | [EVALUATION-GROUPS-5:AC-001], [EVALUATION-GROUPS-5:REQ-001], [EVALUATION-GROUPS-5:REQ-002] |

## Sequencing

1. Add the group request/response models and controller mapping; this establishes the selected REST contract.
2. Add `RuleService.evaluateGroup` to validate and delegate each row to `RuleEvaluator.evaluate`, preserving order and collecting `matched` values; this implements the row-wise behavior without duplicating rule logic.
3. Add MockMvc functional coverage for the rule grammar, true/false combinations, result ordering, and empty rows; run `mvn test` to check the new behavior and existing API compatibility.

## Test strategy

Use Maven Surefire's existing JUnit 5 suite and the API test file. Functional cases assert a true result only when both predicates hold, false results for each failed predicate, preservation of row order, and an empty result for empty input. The independent check targets the service method that performs the ordered mapping. The inspection proof for `REQ-003` checks the same test source against `AC-001`; no test execution is retained yet.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVALUATION-GROUPS-5:AC-001` | `src/main/java/com/ruleengine/api/RuleController.java` `src/main/java/com/ruleengine/service/RuleService.java` `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The Maven test suite passes; functional tests assert true only for balance > 100 and active status, false when either condition fails, ordered results, and empty rows. |
| `EVALUATION-GROUPS-5:REQ-001` | `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each row is evaluated by the existing rule evaluator; matched is true exactly when balance > 100 and status is active. |
| `EVALUATION-GROUPS-5:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java` `src/main/java/com/ruleengine/service/RuleService.java` `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Response contains one Boolean per input row in input order; an empty rows list returns an empty results list. |
| `EVALUATION-GROUPS-5:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Inspection confirms the Maven functional test uses the existing JSON rule structure and checks the account-row outcomes. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `EVALUATION-GROUPS-5:REQ-001` | property | One valid rule and rows with numeric balances around 100 and string statuses including active and non-active values. | `RuleEvaluator.evaluate` | invariant: response.matched equals (balance > 100) AND (status == "active"). |
| P2 | `EVALUATION-GROUPS-5:REQ-002` | property | Ordered lists of valid account rows, including empty, singleton, mixed-result, and reordered inputs. | `RuleService.evaluateGroup` | invariant: results.size() == rows.size() and each results[i] equals the match for rows[i]. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/service/RuleService.java","function":"RuleService.evaluateGroup"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `EVALUATION-GROUPS-5:AC-001` | group-evaluation | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `EVALUATION-GROUPS-5:AC-001` | rule-test-coverage | inspection | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | source-bound |

## Supporting files

None: no supporting configuration or documentation changes are planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

 - **Risk:** Request and response memory use grows with submitted row count; no row limit or performance target is specified. Keep mapping linear and do not retain intermediate row data or add an arbitrary limit. Existing Maven tests verify behavior; production resource impact is not established by this plan.
 - **Validation/security:** The new route accepts caller-provided rules and row data. Apply existing request/rule validation and do not persist submitted rows or rules. Invalid input handling remains consistent with existing API behavior; no new error wording is introduced.
 - **Compatibility:** The additive route leaves `/api/evaluate` and `/api/evaluate/batch` request and response contracts unchanged.
 - **Rollback:** Remove the new mapping, service method, and group request/response models. No persisted data or schema migration needs reversal.

## Prior lessons addressed

- `K-cea5c78fd393`: Does not apply because this plan reuses `RuleEvaluator.evaluate` without changing its numeric calculation; the `REQ-001` functional cases cover the strict balance threshold at and above 100 and add no calculated numeric output.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=dfacd38bea405af397d0bef419f7272147e48812e9bc6180593ce7671d319efa status=captured projection=approved-summary representation-sha256=sha256:74a51f8916237b1babcb6e1256a87971dbc0c2c1b5b0c904ca89b003467d707f brief-sha256=74a51f8916237b1babcb6e1256a87971dbc0c2c1b5b0c904ca89b003467d707f expansion=sfref:v1:story:evaluation-groups-5:d98fef359a2e19845e479dbbc63a532dbe29d5990e2ac740f0a77ed1fb477327 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-5`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `dfacd38bea405af397d0bef419f7272147e48812e9bc6180593ce7671d319efa`

## Summary from “Agent brief”

Add row-wise evaluation of account tuples against a rule requiring balance greater than 100 and active status. Each tuple represents one account row and is evaluated independently; the result is one Boolean per row in input order. The existing JSON rule-condition structure is used, and Maven functional tests cover the example. No UI, storage, or authorization changes are requested.

## Actors

 - Rule author/API client: supplies a rule and ordered account rows for evaluation.
 - Evaluation caller: receives the Boolean match result for each submitted row.

## User scenarios

### S1 — Evaluate each account tuple against the rule

**Priority:** P1
**Actor:** Rule author/API client
**Context:** A customer has multiple account rows; the rule requires balance greater than 100 and active status.

- **Given** ordered account tuples with balance and status values
  **When** the caller evaluates them using the rule
  **Then** each tuple produces a Boolean that is true exactly for balance above 100 and active status

### S2 — Preserve one result for every input row

**Priority:** P2
**Actor:** Evaluation caller

- **Given** an ordered collection of account tuples
  **When** evaluation completes
  **Then** the result contains one Boolean per tuple in the same order, including false for a tuple that does not satisfy the rule

## Failure and empty states

- **Empty:** An empty tuple collection produces an empty result collection and evaluates no rows.
- **Failure:** Invalid rule definitions continue to be rejected by the existing rule validation behavior; no new error shape or wording is specified.
- **Partial:** Not applicable: each row produces an independent Boolean result; partial evaluation behavior is not requested.

## Permissions

Not applicable: this Story does not request a change to the existing API authorization model.

## Boundary conditions

No new limits, maximum row counts, or timeouts are specified. The caller supplies an ordered collection of rows; an empty collection yields an empty result collection as stated in `EVALUATION-GROUPS-5:REQ-002`.

## Requirements

- Each account tuple is evaluated independently. A row matches only when its balance is greater than 100 and its status is active. *(S1)* [EVALUATION-GROUPS-5:REQ-001]
    For any: number balance, string status
    Rule: balance > 100 && status == "active"
- Evaluation returns exactly one Boolean result per input tuple in input order; an empty input collection returns no results. *(S2)* [EVALUATION-GROUPS-5:REQ-002]
- The Maven functional tests exercise the account evaluation using the existing JSON RuleDefinition/ConditionNode rule structure and verify the row-wise results. [scope:SRI-e2761826092c] *(S1)* [EVALUATION-GROUPS-5:REQ-003]

- The Maven test suite passes and includes a functional test using the rule structure to verify true for a row with balance greater than 100 and active status, and false when either condition is not met. *(S1)* [EVALUATION-GROUPS-5:AC-001]

## Non-functional requirements

None: the request specifies no latency, throughput, availability, accessibility, privacy, or retention target.

## Assumptions

 - The recorded clarification defines one tuple as one account row and requires independent evaluation with a Boolean result per row.
 - “Rule grammar” refers to the project's existing JSON RuleDefinition/ConditionNode structure; no separate textual rule syntax is introduced by this specification.
 - Empty input follows collection semantics and produces an empty result collection.

## Out of scope

 - No UI, persistence, rule-authoring interface, new authorization policy, or separate textual grammar.
 - No change to existing rule evaluation behavior beyond evaluating each supplied tuple independently for this account rule.

> Exact source expansion: `sfref:v1:story:evaluation-groups-5:d98fef359a2e19845e479dbbc63a532dbe29d5990e2ac740f0a77ed1fb477327`. Use `singularity-flow show sfref:v1:story:evaluation-groups-5:d98fef359a2e19845e479dbbc63a532dbe29d5990e2ac740f0a77ed1fb477327 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The approved specification requires one Boolean result per row but does not choose an API contract. The repository currently has `POST /api/evaluate` for one rule and one data map, and `/api/evaluate/batch` for several rules against one data map. Which interface should the plan target? I recommend an additive endpoint so existing contracts remain unchanged. _(version 1)_
  - **Answer:** Add POST /api/evaluate/group; accept one rule and rows; return ordered Boolean results
<!-- singularity-flow:planning-clarifications:end -->
